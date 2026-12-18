package com.nushop.assistant;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ShoppingAssistant {
    private final ProductQueryParser parser;
    private final ProductSearchService productSearch;
    private final HelpService help;

    public ShoppingAssistant(ProductQueryParser parser, ProductSearchService productSearch, HelpService help) {
        this.parser = parser;
        this.productSearch = productSearch;
        this.help = help;
    }

    public String answer(String message) {
        if (message == null || message.isBlank()) return "Please provide a message.";
        if (help.handles(message)) return help.answer(message);
        if (needsProductReference(message)) {
            return "Which product do you mean? Tell me the product name or what you are looking for.";
        }
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return "I cannot read that number. Please clarify.";
        }
        if (query.unsupported != null) {
            return "I cannot reliably interpret: " + query.unsupported + ". Please clarify.";
        }
        if (query.filters().isEmpty() && query.preferences().isEmpty()) {
            return "Please tell me what kind of clothing you are looking for.";
        }
        List<Variant> matches = productSearch.search(query);
        if (matches.isEmpty()) return "No in-stock variants match all stated constraints.";
        StringBuilder answer = new StringBuilder();
        for (Variant variant : matches) {
            appendVariant(answer, variant);
        }
        return answer.toString().trim();
    }

    String explain(String message) {
        if (message == null || message.isBlank()) return "Intent: clarification (empty message)";
        if (help.handles(message)) return "Intent: help";
        if (needsProductReference(message)) return "Intent: clarification (which product?)";
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return "Intent: clarification (unreadable number)";
        }
        List<String> filters = query.filters();
        List<String> preferences = query.preferences();
        String intent = query.unsupported != null || (filters.isEmpty() && preferences.isEmpty())
                ? "clarification" : "product search";
        String explanation = "Intent: " + intent + "\nFilters: " + filters + "\nPreferences: " + preferences;
        if (query.unsupported != null) explanation += "\nUnrecognized: " + query.unsupported;
        return explanation;
    }

    private boolean needsProductReference(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        return text.matches(".*\\b(?:this|that|it)\\b.*") && text.matches(".*\\b(?:available|in stock)\\b.*");
    }

    private void appendVariant(StringBuilder answer, Variant variant) {
        answer.append(variant.productId).append(" | ").append(variant.sku).append(" | ").append(variant.title);
        if (variant.color != null) answer.append(" | color=").append(variant.color);
        if (variant.size != null) answer.append(" | size=").append(variant.size);
        if (variant.waist != null) answer.append(" | waist=").append(variant.waist);
        if (variant.inseam != null) answer.append(" | inseam=").append(variant.inseam);
        answer.append(" | Rs ").append(variant.price).append(" | stock=").append(variant.stock).append('\n');
    }
}
