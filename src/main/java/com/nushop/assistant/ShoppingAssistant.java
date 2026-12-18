package com.nushop.assistant;

import com.nushop.assistant.help.HelpService;
import com.nushop.assistant.product.ProductQuery;
import com.nushop.assistant.product.ProductQueryParser;
import com.nushop.assistant.product.ProductSearchService;
import com.nushop.assistant.product.Variant;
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
        if (query.getUnsupported() != null) {
            return "I cannot reliably interpret: " + query.getUnsupported() + ". Please clarify.";
        }
        if (query.getFilters().isEmpty() && query.getPreferences().isEmpty()) {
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

    public String explain(String message) {
        if (message == null || message.isBlank()) return "Intent: clarification (empty message)";
        if (help.handles(message)) return "Intent: help";
        if (needsProductReference(message)) return "Intent: clarification (which product?)";
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return "Intent: clarification (unreadable number)";
        }
        List<String> filters = query.getFilters();
        List<String> preferences = query.getPreferences();
        String intent = query.getUnsupported() != null || (filters.isEmpty() && preferences.isEmpty())
                ? "clarification" : "product search";
        String explanation = "Intent: " + intent + "\nFilters: " + filters + "\nPreferences: " + preferences;
        if (query.getUnsupported() != null) explanation += "\nUnrecognized: " + query.getUnsupported();
        return explanation;
    }

    private boolean needsProductReference(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        return text.matches(".*\\b(?:this|that|it)\\b.*") && text.matches(".*\\b(?:available|in stock)\\b.*");
    }

    private void appendVariant(StringBuilder answer, Variant variant) {
        answer.append(variant.getProductId()).append(" | ").append(variant.getSku()).append(" | ").append(variant.getTitle());
        if (variant.getColor() != null) answer.append(" | color=").append(variant.getColor());
        if (variant.getSize() != null) answer.append(" | size=").append(variant.getSize());
        if (variant.getWaist() != null) answer.append(" | waist=").append(variant.getWaist());
        if (variant.getInseam() != null) answer.append(" | inseam=").append(variant.getInseam());
        answer.append(" | Rs ").append(variant.getPrice()).append(" | stock=").append(variant.getStock()).append('\n');
    }
}
