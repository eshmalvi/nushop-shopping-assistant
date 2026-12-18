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
        String text = message.toLowerCase(Locale.ROOT);
        if (isHelpQuestion(text) && !isProductRequest(text)) return help.answer(message);
        ProductQuery query;
        try {
            query = parser.parse(message);
        } catch (NumberFormatException e) {
            return "I cannot read that number. Please clarify.";
        }
        if (query.unsupported != null) {
            return "I cannot reliably interpret: " + query.unsupported + ". Please clarify.";
        }
        if (query.category == null && query.color == null && query.size == null && query.material == null
                && query.occasion == null && query.sleeve == null && query.waist == null
                && query.inseam == null && query.maxPrice == null && query.minPrice == null
                && !query.weddingPreference && !query.understatedPreference && !query.cheapest) {
            return "Please tell me what kind of clothing you are looking for.";
        }
        List<Variant> matches = productSearch.search(query);
        if (matches.isEmpty()) return "No in-stock variants match all stated constraints.";
        StringBuilder answer = new StringBuilder();
        for (Variant variant : matches) {
            answer.append(String.format("%s | %s | %s | color=%s | size=%s | waist=%s | inseam=%s | Rs %d | stock=%d%n",
                    variant.productId, variant.sku, variant.title, variant.color, variant.size,
                    variant.waist, variant.inseam, variant.price, variant.stock));
        }
        return answer.toString().trim();
    }

    private boolean isProductRequest(String text) {
        boolean product = text.matches(".*\\b(shirts?|trousers?|kurtas?|dress(?:es)?)\\b.*");
        boolean policy = text.matches(".*\\b(return|returns|returning|exchange|exchanges|exchanging|refund|refunds|delivery|shipping|cod|payment|payments|cancel|cancelled|damaged)\\b.*");
        return product && !policy;
    }

    private boolean isHelpQuestion(String text) {
        return text.matches(".*\\b(return|returns|returning|exchange|exchanges|exchanging|refund|refunds|delivery|deliver|shipping|ship|order|orders|payment|payments|pay|accept|cod|cash on delivery|nepal|international|overseas|support|complaint)\\b.*");
    }
}
