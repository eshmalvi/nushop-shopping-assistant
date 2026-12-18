package com.nushop.assistant.help;

import static com.nushop.assistant.constants.HelpConstants.ANCHOR_WORD_SEPARATOR;
import static com.nushop.assistant.constants.HelpConstants.ARTICLE_ID_KEY;
import static com.nushop.assistant.constants.HelpConstants.CURRENT_STATUS;
import static com.nushop.assistant.constants.HelpConstants.FRONTMATTER_SEPARATOR_REGEX;
import static com.nushop.assistant.constants.HelpConstants.HELP_ARTICLE_RESOURCES;
import static com.nushop.assistant.constants.HelpConstants.METADATA_KEY_SEPARATOR;
import static com.nushop.assistant.constants.HelpConstants.NON_ANCHOR_CHARACTER_REGEX;
import static com.nushop.assistant.constants.HelpConstants.SECTION_HEADING_PREFIX;
import static com.nushop.assistant.constants.HelpConstants.STATUS_KEY;
import static com.nushop.assistant.constants.HelpConstants.TITLE_KEY;
import static com.nushop.assistant.constants.HelpConstants.URL_ANCHOR_SEPARATOR;
import static com.nushop.assistant.constants.HelpConstants.URL_KEY;
import static com.nushop.assistant.constants.HelpConstants.VERSION_KEY;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.LINE_BREAK;
import static com.nushop.assistant.constants.TextConstants.LINE_BREAK_REGEX;
import static com.nushop.assistant.constants.TextConstants.SPACE_CHARACTER;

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
                .getResources(HELP_ARTICLE_RESOURCES);
        for (Resource resource : resources) {
            String markdown;
            try (InputStream input = resource.getInputStream()) {
                markdown = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            String[] parts = markdown.split(FRONTMATTER_SEPARATOR_REGEX, 3);
            if (parts.length < 3 || !CURRENT_STATUS.equals(metadata(parts[1], STATUS_KEY))) continue;
            String id = metadata(parts[1], ARTICLE_ID_KEY);
            String title = metadata(parts[1], TITLE_KEY);
            String url = metadata(parts[1], URL_KEY);
            String version = metadata(parts[1], VERSION_KEY);
            if (id == null || title == null || url == null || version == null) continue;
            String[] lines = parts[2].split(LINE_BREAK_REGEX);
            String heading = null;
            StringBuilder body = new StringBuilder();
            for (String line : lines) {
                if (line.startsWith(SECTION_HEADING_PREFIX)) {
                    if (heading != null) addSection(result, id, title, url, version, heading, body.toString());
                    heading = line.substring(SECTION_HEADING_PREFIX.length()).trim();
                    body = new StringBuilder();
                } else {
                    body.append(line).append(LINE_BREAK);
                }
            }
            addSection(result, id, title, url, version, heading == null ? title : heading, body.toString());
        }
        return result;
    }

    private String metadata(String frontmatter, String key) {
        String prefix = key + METADATA_KEY_SEPARATOR;
        for (String line : frontmatter.split(LINE_BREAK_REGEX)) {
            if (line.startsWith(prefix)) return line.substring(prefix.length()).trim();
        }
        return null;
    }

    private void addSection(List<HelpSection> result, String id, String title, String url,
            String version, String heading, String body) {
        String sectionUrl = heading.equals(title) ? url
                : url + URL_ANCHOR_SEPARATOR + heading.toLowerCase(Locale.ROOT)
                        .replaceAll(NON_ANCHOR_CHARACTER_REGEX, EMPTY_TEXT).replace(SPACE_CHARACTER, ANCHOR_WORD_SEPARATOR);
        result.add(new HelpSection(id, title, heading, sectionUrl, version, body.trim()));
    }
}
