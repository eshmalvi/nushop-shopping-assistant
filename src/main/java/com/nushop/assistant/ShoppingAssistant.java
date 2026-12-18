package com.nushop.assistant;

import static com.nushop.assistant.AssistantConstants.*;

import com.nushop.assistant.help.HelpService;
import com.nushop.assistant.product.ProductQuery;
import com.nushop.assistant.product.ProductQueryParser;
import com.nushop.assistant.product.ProductSearchService;
import com.nushop.assistant.product.Variant;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShoppingAssistant {
    private final ProductQueryParser parser;
    private final ProductSearchService productSearch;
    private final HelpService help;

    public String answer(String message) {
        if (message == null || message.isBlank()) return EMPTY_MESSAGE;
        if (help.handles(message)) return help.answer(message);
        if (needsProductReference(message)) {
            return PRODUCT_REFERENCE;
        }
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return UNREADABLE_NUMBER;
        }
        if (query.getUnsupported() != null) {
            return "I cannot reliably interpret: " + query.getUnsupported() + ". Please clarify.";
        }
        if (query.getFilters().isEmpty() && query.getPreferences().isEmpty()) {
            return CLOTHING_REQUEST;
        }
        List<Variant> matches = productSearch.search(query);
        if (matches.isEmpty()) return NO_MATCH;
        StringBuilder answer = new StringBuilder();
        for (Variant variant : matches) {
            appendVariant(answer, variant);
        }
        return answer.toString().trim();
    }

    public String explain(String message) {
        if (message == null || message.isBlank()) return EMPTY_INTENT;
        if (help.handles(message)) return HELP_INTENT;
        if (needsProductReference(message)) return PRODUCT_REFERENCE_INTENT;
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return NUMBER_INTENT;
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
