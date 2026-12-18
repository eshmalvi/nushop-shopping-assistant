package com.nushop.assistant.help;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
class HelpArticleLoader {
    List<HelpSection> loadSections() throws IOException {
        List<HelpSection> result = new ArrayList<>();
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:data/help_centre/*.md");
        for (Resource resource : resources) {
            String markdown;
            try (InputStream input = resource.getInputStream()) {
                markdown = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            String[] parts = markdown.split("(?m)^---[ \t]*$", 3);
            if (parts.length < 3 || !"current".equals(metadata(parts[1], "status"))) continue;
            String id = metadata(parts[1], "article_id");
            String title = metadata(parts[1], "title");
            String url = metadata(parts[1], "url");
            String version = metadata(parts[1], "version");
            if (id == null || title == null || url == null || version == null) continue;
            String[] lines = parts[2].split("\\R");
            String heading = null;
            StringBuilder body = new StringBuilder();
            for (String line : lines) {
                if (line.startsWith("## ")) {
                    if (heading != null) addSection(result, id, title, url, version, heading, body.toString());
                    heading = line.substring(3).trim();
                    body = new StringBuilder();
                } else {
                    body.append(line).append("\n");
                }
            }
            if (heading == null) {
                addSection(result, id, title, url, version, title, body.toString());
            } else {
                addSection(result, id, title, url, version, heading, body.toString());
            }
        }
        return result;
    }

    private String metadata(String frontmatter, String key) {
        for (String line : frontmatter.split("\\R")) {
            if (line.startsWith(key + ":")) return line.substring(key.length() + 1).trim();
        }
        return null;
    }

    private void addSection(List<HelpSection> result, String id, String title, String url,
            String version, String heading, String body) {
        HelpSection section = new HelpSection();
        section.articleId = id;
        section.title = title;
        section.section = heading;
        section.url = url;
        if (!heading.equals(title)) {
            section.url += "#" + heading.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 -]", "").replace(' ', '-');
        }
        section.version = version;
        section.text = body.trim();
        result.add(section);
    }
}
