package com.nushop.assistant;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class HelpService {
    private final List<HelpSection> sections;

    public HelpService() throws IOException {
        sections = loadSections();
    }

    public String answer(String message) {
        String text = message.toLowerCase(Locale.ROOT).replaceAll("[’']", "");
        String article = null;
        String heading = null;
        String note = "";
        if (text.matches(".*\\b(where is my order|track my order|order status|my order status)\\b.*")) {
            return unknown();
        }
        if (text.matches(".*\\b(nepal|international|overseas|abroad)\\b.*")) {
            return unknown();
        }
        if (text.matches(".*\\b(cod|cash on delivery)\\b.*")) {
            article = "HC-008";
        } else if (text.matches(".*\\b(exchange|exchanges|exchanging|swap|swapping)\\b.*")) {
            article = "HC-014";
            heading = "Exchanging for a different size";
        } else if (text.matches(".*\\b(return|returns|returning)\\b.*")) {
            article = "HC-014";
            heading = "Returning for a refund";
        } else if (text.matches(".*\\b(delivery|shipping|ship)\\b.*")
                && text.matches(".*\\b(free|charge|charges|cost|fee|fees|price)\\b.*")) {
            article = "HC-001";
            heading = text.contains("express") ? "Express delivery" : "When delivery is free";
        } else if (text.matches(".*\\b(delivery|deliver|arrive|arrival|shipping)\\b.*")
                && text.matches(".*\\b(when|how long|time|times|days|timeline|timelines)\\b.*")) {
            article = "HC-002";
            heading = "Standard delivery";
            if (text.matches(".*\\b(my|mine)\\b.*")) {
                note = "I cannot see your order status. General delivery timelines: ";
            }
        } else if (text.matches(".*\\b(refund|refunds)\\b.*")
                && text.matches(".*\\b(when|how long|time|times|days|reach|receive)\\b.*")) {
            article = "HC-003";
            heading = "When the money reaches you";
        } else if (text.matches(".*\\b(payment|payments|pay|accept|upi|cards?)\\b.*")) {
            article = "HC-006";
            heading = "What we accept";
        }
        if (article == null) return unknown();
        boolean unspecifiedReturnCost = text.contains("return")
                && text.matches(".*\\b(cost|fee|free|charge|charges|shipping|pickup)\\b.*");
        boolean unknownPaymentMethod = text.matches(".*\\b(paypal|coupon|coupons|gift|voucher|wallet|bnpl)\\b.*");
        if (unspecifiedReturnCost || unknownPaymentMethod) {
            note = "I cannot confirm the requested detail from the articles. Relevant policy: " + note;
        }
        for (HelpSection section : sections) {
            if (section.articleId.equals(article) && (heading == null || section.section.equals(heading))) {
                return note + section.text.replace("**", "").trim() + "\nSource: " + section.title + " | "
                        + section.section + " | version " + section.version + " | " + section.url;
            }
        }
        return unknown();
    }

    private String unknown() {
        return "I don't know from the available help articles. Please contact store support.";
    }

    private List<HelpSection> loadSections() throws IOException {
        List<HelpSection> result = new ArrayList<>();
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:data/help_centre/*.md");
        for (Resource resource : resources) {
            String markdown;
            try (InputStream input = resource.getInputStream()) {
                markdown = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            String[] parts = markdown.split("---", 3);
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
