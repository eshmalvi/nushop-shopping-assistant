package com.nushop.assistant;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

@Service
public class HelpService {
    private final List<HelpSection> sections;

    public HelpService() throws IOException {
        sections = List.copyOf(loadSections());
    }

    boolean handles(String message) {
        String text = normalize(message);
        return has(text, "returns?|returning|exchang(e|es|ing)|swap|refunds?|deliver(y|ed)?|shipping|ship|"
                + "pay(ment|ments)?|accept|cod|cash on delivery|emi|upi|cancel(l?ing|l?ed|lation)?|"
                + "damaged|wrong item|coupons?|promo codes?|size (guide|chart)|telephone number|"
                + "support|contact|complaint|phone number|customer service|track(ing)?|order status|"
                + "where (is|s) my order|has my order (shipped|dispatched)|order arriv(e|ed)");
    }

    String answer(String message) {
        String text = normalize(message);
        if (has(text, "refunds?") && has(text, "track(ing)?|status|did .* go through")) return unknown();
        if (has(text, "track(ing)?|order status|where (is|s) my order|has my order (shipped|dispatched)")) {
            return "I don't know your order status. Check My Orders or contact store support.";
        }
        if (has(text, "ship(ping)? to|deliver(y)? to|international|overseas|abroad|nepal")) return unknown();
        if (has(text, "rude|complaint|complain")) {
            return "I cannot investigate the incident here. Please contact store support.\n\n" + cite("HC-011");
        }
        if (has(text, "phone number|telephone number")) {
            return "The help article does not list a phone number. Here are the published support options:\n\n"
                    + cite("HC-011");
        }
        if (has(text, "contact|support|customer service")) return cite("HC-011");
        if (has(text, "size (guide|chart)")) return sizeGuide(text);
        if (has(text, "cancel(l?ing|l?ed|lation)?")) {
            if (has(text, "after dispatch|already (shipped|dispatched)|once dispatched")) {
                return cite("HC-004", "After dispatch");
            }
            if (has(text, "before dispatch|not (yet )?(shipped|dispatched)")) {
                return cite("HC-004", "Before dispatch");
            }
            return cite("HC-004", "Before dispatch", "After dispatch");
        }
        if (has(text, "damaged|wrong item")) return cite("HC-007", "What to do", "What happens next");
        if (has(text, "refunds?") && has(text, "when|how long|time|days|reach|receive|card|bank account")) {
            String policy = cite("HC-003", "After we receive the item", "When the money reaches you");
            return has(text, "my") ? "I cannot see your refund status. General refund timelines:\n\n" + policy : policy;
        }
        if (has(text, "returns?|returning|exchang(e|es|ing)|swap|refunds?")) return returnsAndExchanges(text);
        if (has(text, "gift cards?|paypal|wallets?|bnpl|vouchers?|apple pay|google pay")) return unknown();
        if (has(text, "coupons?|promo codes?")) {
            if (has(text, "give me|active|today|any (codes?|coupons?)|what (is|s) (the|a|your) (coupon|promo) code")) {
                return unknown();
            }
            if (has(text, "sale|discounted|marked down")) return cite("HC-010", "Sale items");
            return cite("HC-010", "Using a coupon");
        }
        if (has(text, "cod|cash on delivery|pay on delivery")) {
            String policy = cite("HC-008");
            if (has(text, "my pincode|for my order|in my area|pin ?code [0-9]+")) {
                return "I cannot check whether your order or pincode is eligible. General policy:\n\n" + policy;
            }
            return policy;
        }
        if (has(text, "emi")) return cite("HC-006", "EMI");
        if (has(text, "payment methods?|payment options?|how (can|do) i pay|upi|credit cards?|debit cards?|net banking")) {
            return cite("HC-006", "What we accept");
        }
        if (has(text, "delivery|deliver|arrive|arrival|shipping")) return delivery(text);
        return unknown();
    }

    private String returnsAndExchanges(String text) {
        boolean returns = has(text, "returns?|returning|refunds?");
        boolean exchange = has(text, "exchang(e|es|ing)|swap");
        if (has(text, "store credit|gift cards?|in store|at the store|to the store")) return unknown();
        if (exchange && has(text, "colou?rs?|different (item|product|style)|another (item|product|style)")) {
            return unknown();
        }
        if (has(text, "pick ?up") && has(text, "when|how long|how soon|how many days|schedul(e|ed|ing)")) {
            String policy = cite("HC-014", "How to start one");
            return has(text, "my") ? "I cannot see your pickup appointment. General policy:\n\n" + policy : policy;
        }
        if (has(text, "cost|fee|fees|free|charges?|shipping|pick ?up")) {
            if (returns) return unknown();
            return cite("HC-014", "Exchanging for a different size");
        }
        if (has(text, "how (do|can|should) i|where (do|can) i|start|request|initiate")) {
            return cite("HC-014", "How to start one");
        }
        if (returns && exchange) return cite("HC-014", "Returning for a refund", "Exchanging for a different size");
        if (exchange) return cite("HC-014", "Exchanging for a different size");
        return cite("HC-014", "Returning for a refund");
    }

    private String delivery(String text) {
        boolean express = has(text, "express");
        if (has(text, "free|charges?|cost|fees?|how much|price")) {
            return cite("HC-001", express ? "Express delivery" : "When delivery is free");
        }
        if (has(text, "delays?|delayed|late|hasn?t arrived")) {
            return "I cannot see why an individual order is late. General policy:\n\n" + cite("HC-002", "Delays");
        }
        if (!express && has(text, "when|how long|how soon|times?|days|timelines?")) {
            String policy = cite("HC-002", "Standard delivery");
            if (has(text, "my")) return "I cannot see your order status. General delivery timelines:\n\n" + policy;
            return policy;
        }
        return unknown();
    }

    private String sizeGuide(String text) {
        if (has(text, "shirts?")) return cite("HC-005", "Men's shirts");
        if (has(text, "trousers?")) return cite("HC-005", "Men's trousers");
        if (has(text, "kurtas?|dress(es)?")) return cite("HC-005", "Women's kurtas and dresses");
        return cite("HC-005", "Men's shirts", "Men's trousers", "Women's kurtas and dresses");
    }

    private String cite(String article, String... headings) {
        List<String> answers = new ArrayList<>();
        if (headings.length == 0) {
            for (HelpSection section : sections) {
                if (section.articleId.equals(article)) answers.add(format(section));
            }
        } else {
            for (String heading : headings) {
                for (HelpSection section : sections) {
                    if (section.articleId.equals(article) && section.section.equals(heading)) answers.add(format(section));
                }
            }
            if (answers.size() != headings.length) return unknown();
        }
        return answers.isEmpty() ? unknown() : String.join("\n\n", answers);
    }

    private String format(HelpSection section) {
        return section.text.replace("**", "").trim() + "\nSource: " + section.title + " | "
                + section.section + " | version " + section.version + " | " + section.url;
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[’']", "").replaceAll("\\s+", " ").trim();
    }

    private boolean has(String text, String words) {
        return Pattern.compile("\\b(?:" + words + ")\\b").matcher(text).find();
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
