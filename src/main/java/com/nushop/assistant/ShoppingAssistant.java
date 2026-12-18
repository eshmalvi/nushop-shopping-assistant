package com.nushop.assistant;

import static com.nushop.assistant.constants.AssistantConstants.AVAILABILITY_PATTERN;
import static com.nushop.assistant.constants.AssistantConstants.CLARIFICATION_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.CLOTHING_REQUEST;
import static com.nushop.assistant.constants.AssistantConstants.COLOR_FIELD;
import static com.nushop.assistant.constants.AssistantConstants.EMPTY_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.EMPTY_MESSAGE;
import static com.nushop.assistant.constants.AssistantConstants.EXPLANATION_FORMAT;
import static com.nushop.assistant.constants.AssistantConstants.FIELD_SEPARATOR;
import static com.nushop.assistant.constants.AssistantConstants.HELP_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.INSEAM_FIELD;
import static com.nushop.assistant.constants.AssistantConstants.NO_MATCH;
import static com.nushop.assistant.constants.AssistantConstants.NUMBER_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.PRICE_FIELD;
import static com.nushop.assistant.constants.AssistantConstants.PRODUCT_PRONOUN_PATTERN;
import static com.nushop.assistant.constants.AssistantConstants.PRODUCT_REFERENCE;
import static com.nushop.assistant.constants.AssistantConstants.PRODUCT_REFERENCE_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.PRODUCT_SEARCH_INTENT;
import static com.nushop.assistant.constants.AssistantConstants.SIZE_FIELD;
import static com.nushop.assistant.constants.AssistantConstants.STOCK_FIELD;
import static com.nushop.assistant.constants.AssistantConstants.UNREADABLE_NUMBER;
import static com.nushop.assistant.constants.AssistantConstants.UNRECOGNIZED_FORMAT;
import static com.nushop.assistant.constants.AssistantConstants.UNSUPPORTED_QUERY_FORMAT;
import static com.nushop.assistant.constants.AssistantConstants.WAIST_FIELD;
import static com.nushop.assistant.constants.TextConstants.LINE_BREAK;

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
            return UNSUPPORTED_QUERY_FORMAT.formatted(query.getUnsupported());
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
                ? CLARIFICATION_INTENT : PRODUCT_SEARCH_INTENT;
        String explanation = EXPLANATION_FORMAT.formatted(intent, filters, preferences);
        if (query.getUnsupported() != null) explanation += UNRECOGNIZED_FORMAT.formatted(query.getUnsupported());
        return explanation;
    }

    private boolean needsProductReference(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        return PRODUCT_PRONOUN_PATTERN.matcher(text).matches() && AVAILABILITY_PATTERN.matcher(text).matches();
    }

    private void appendVariant(StringBuilder answer, Variant variant) {
        answer.append(variant.getProductId()).append(FIELD_SEPARATOR)
                .append(variant.getSku()).append(FIELD_SEPARATOR).append(variant.getTitle());
        if (variant.getColor() != null) answer.append(COLOR_FIELD).append(variant.getColor());
        if (variant.getSize() != null) answer.append(SIZE_FIELD).append(variant.getSize());
        if (variant.getWaist() != null) answer.append(WAIST_FIELD).append(variant.getWaist());
        if (variant.getInseam() != null) answer.append(INSEAM_FIELD).append(variant.getInseam());
        answer.append(PRICE_FIELD).append(variant.getPrice()).append(STOCK_FIELD).append(variant.getStock()).append(LINE_BREAK);
    }
}
