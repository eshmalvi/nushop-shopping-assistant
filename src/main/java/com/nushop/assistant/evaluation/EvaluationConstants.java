package com.nushop.assistant.evaluation;

import java.util.List;
import java.util.regex.Pattern;

final class EvaluationConstants {
    static final List<String> SHIRT_COLORS = List.of("navy", "white", "maroon", "black", "beige");
    static final List<String> SHIRT_SIZES = List.of("s", "m", "l", "xl");
    static final List<String> KURTA_COLORS = List.of("maroon", "off white", "teal");
    static final List<String> KURTA_SIZES = List.of("s", "l", "xxl");
    static final List<String> DRESS_COLORS = List.of("black", "blush", "ivory");
    static final List<String> DRESS_SIZES = List.of("xs", "s", "m");
    static final List<String> WAIST_SIZES = List.of("28", "30", "32", "34", "36", "38");
    static final List<String> INSEAM_LENGTHS = List.of("30", "32");
    static final String LARGE_SIZE = "l";
    static final String FORMAL_OCCASION = "formal";
    static final String EMBROIDERED_WORK = "embroidered";

    static final String CHEAPEST_TROUSER_QUERY_FORMAT = "cheapest formal trousers in %s";
    static final String BELOW_BUDGET_TROUSER_QUERY_FORMAT = "show me trousers in %s below ₹2,100";
    static final String TROUSER_RANGE_QUERY_FORMAT = "trousers size %sx%s between 1500 and 2500";
    static final String INCLUSIVE_BUDGET_QUERY_FORMAT = "I'm looking for a %s %s size %s up to %s";
    static final String EXCLUSIVE_BUDGET_QUERY_FORMAT = "%s %s in %s under %s";
    static final String COTTON_KURTA_QUERY = "cotton kurta size L";
    static final String NON_EMBROIDERED_KURTA_QUERY = "kurta but not embroidered";

    static final Pattern PURCHASE_FACTS = Pattern.compile(" \\| Rs (\\d+) \\| stock=(\\d+)$");
    static final String PRODUCT_FIELD_SEPARATOR_REGEX = " \\| ";
    static final String NO_MATCH_PREFIX = "No in-stock";
    static final String CANNOT_PREFIX = "I cannot";
    static final String PLEASE_PREFIX = "Please";
    static final String PRODUCT_REFERENCE_PREFIX = "Which product";

    static final String HELP_URL = "https://nushop.in/help/";
    static final String CITATION_PREFIX = "Source:";
    static final String EXPECTED_CITATION_FORMAT = CITATION_PREFIX + " %s | %s%s";
    static final String OBSOLETE_RETURNS_SLUG = "returns-policy-old";
    static final String OBSOLETE_RETURN_WINDOW = "14 days";
    static final String UNKNOWN_HELP_PREFIX = "I don't know";

    static final String PRODUCT_DETAIL_FORMAT = "  %s | wrong=%s missed=%s bad facts=%s refusal=%s order error=%s unstated empty=%s";
    static final String PRODUCT_REPORT_FORMAT = """
            Product queries: %s
            Expected matching variant occurrences: %s
            Wrong returned variant occurrences: %s
            Missed variant occurrences: %s
            Incorrect price, stock or output rows: %s
            Incorrect no-match replies: %s
            Non-empty replies where none qualify: %s
            Empty results not stated plainly: %s
            Parser refusals: %s
            Cheapest-first ordering errors: %s
            """;
    static final String HELP_REPORT_FORMAT = """
            Help answer and citation checks: %s/%s
            Unsupported help abstentions: %s/%s
            """;
    static final String MISSING_FACT_OR_CITATION_FORMAT = "  Missing fact or exact citation: %s";
    static final String DID_NOT_ABSTAIN_FORMAT = "  Did not abstain: %s";

    static final List<HelpCase> SUPPORTED_HELP_CASES = List.of(
            new HelpCase("is the return window still 14 days?", "10 days",
                    "Returns & exchanges | Returning for a refund | version 3", "returns-exchanges#returning-for-a-refund"),
            new HelpCase("do you exchange sizes", "7 days",
                    "Returns & exchanges | Exchanging for a different size | version 3", "returns-exchanges#exchanging-for-a-different-size"),
            new HelpCase("is delivery free", "Rs 999",
                    "Delivery charges | When delivery is free | version 2", "delivery-charges#when-delivery-is-free"),
            new HelpCase("can I pay cash on delivery", "Rs 5,000", "Cash on delivery | Cash on delivery | version 1", "cod"),
            new HelpCase("can I cancel after dispatch", "cannot be cancelled",
                    "Cancelling an order | After dispatch | version 1", "cancel-order#after-dispatch"),
            new HelpCase("when does my return pickup happen", "within two working days",
                    "Returns & exchanges | How to start one | version 3", "returns-exchanges#how-to-start-one"),
            new HelpCase("how long do card refunds take", "Cards: 5-7 working days",
                    "Refund timelines | When the money reaches you | version 1", "refund-timelines#when-the-money-reaches-you"),
            new HelpCase("can I stack coupons with bank offers", "Coupons do not stack with bank offers",
                    "Offers and coupons | Using a coupon | version 4", "offers-coupons#using-a-coupon"));
    static final List<String> UNSUPPORTED_HELP_QUERIES = List.of("where is my order", "do you ship to Nepal", "is returning an item free",
            "can I exchange for a different colour", "how long does express delivery take", "do you accept PayPal");

    private EvaluationConstants() {
    }

    record HelpCase(String message, String fact, String citationLabel, String urlPath) {
        boolean hasCitation(String line) {
            return line.equals(EXPECTED_CITATION_FORMAT.formatted(citationLabel, HELP_URL, urlPath));
        }
    }
}
