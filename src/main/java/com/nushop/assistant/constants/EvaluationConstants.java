package com.nushop.assistant.constants;

import java.util.List;
import java.util.regex.Pattern;

public final class EvaluationConstants {
    public static final List<String> SHIRT_COLORS = List.of("navy", "white", "maroon", "black", "beige");
    public static final List<String> SHIRT_SIZES = List.of("s", "m", "l", "xl");
    public static final List<String> KURTA_COLORS = List.of("maroon", "off white", "teal");
    public static final List<String> KURTA_SIZES = List.of("s", "l", "xxl");
    public static final List<String> DRESS_COLORS = List.of("black", "blush", "ivory");
    public static final List<String> DRESS_SIZES = List.of("xs", "s", "m");
    public static final List<String> WAIST_SIZES = List.of("28", "30", "32", "34", "36", "38");
    public static final List<String> INSEAM_LENGTHS = List.of("30", "32");
    public static final String LARGE_SIZE = "l";
    public static final String FORMAL_OCCASION = "formal";
    public static final String EMBROIDERED_WORK = "embroidered";

    public static final String CHEAPEST_TROUSER_QUERY_FORMAT = "cheapest formal trousers in %s";
    public static final String BELOW_BUDGET_TROUSER_QUERY_FORMAT = "show me trousers in %s below ₹2,100";
    public static final String TROUSER_RANGE_QUERY_FORMAT = "trousers size %sx%s between 1500 and 2500";
    public static final String INCLUSIVE_BUDGET_QUERY_FORMAT = "I'm looking for a %s %s size %s up to %s";
    public static final String EXCLUSIVE_BUDGET_QUERY_FORMAT = "%s %s in %s under %s";
    public static final String COTTON_KURTA_QUERY = "cotton kurta size L";
    public static final String NON_EMBROIDERED_KURTA_QUERY = "kurta but not embroidered";

    public static final Pattern PURCHASE_FACTS = Pattern.compile(" \\| Rs (\\d+) \\| stock=(\\d+)$");
    public static final String PRODUCT_FIELD_SEPARATOR_REGEX = " \\| ";
    public static final String UNDERSTOOD_PREFIX = "Understood:";
    public static final String NO_MATCH_PREFIX = "No in-stock";
    public static final String CANNOT_PREFIX = "I cannot";
    public static final String PLEASE_PREFIX = "Please";
    public static final String PRODUCT_REFERENCE_PREFIX = "Which product";

    private static final String HELP_URL = "https://nushop.in/help/";
    public static final String CITATION_PREFIX = "Source:";
    private static final String EXPECTED_CITATION_FORMAT = CITATION_PREFIX + " %s | %s%s";
    public static final String OBSOLETE_RETURNS_SLUG = "returns-policy-old";
    public static final String OBSOLETE_RETURN_WINDOW = "14 days";
    public static final String UNKNOWN_HELP_PREFIX = "I don't know";

    public static final String PRODUCT_DETAIL_FORMAT = "  %s | wrong=%s missed=%s bad facts=%s refusal=%s order error=%s unstated empty=%s";
    public static final String PRODUCT_REPORT_FORMAT = """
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
    public static final String HELP_REPORT_FORMAT = """
            Help answer and citation checks: %s/%s
            Unsupported help abstentions: %s/%s
            """;
    public static final String MISSING_FACT_OR_CITATION_FORMAT = "  Missing fact or exact citation: %s";
    public static final String DID_NOT_ABSTAIN_FORMAT = "  Did not abstain: %s";

    public static final List<HelpCase> SUPPORTED_HELP_CASES = List.of(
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
    public static final List<String> UNSUPPORTED_HELP_QUERIES = List.of("where is my order", "do you ship to Nepal", "is returning an item free",
            "can I exchange for a different colour", "how long does express delivery take", "do you accept PayPal");

    private EvaluationConstants() {
    }

    public record HelpCase(String message, String fact, String citationLabel, String urlPath) {
        public boolean hasCitation(String line) {
            return line.equals(EXPECTED_CITATION_FORMAT.formatted(citationLabel, HELP_URL, urlPath));
        }
    }
}
