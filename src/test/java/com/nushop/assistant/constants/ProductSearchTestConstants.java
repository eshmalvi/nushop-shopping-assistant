package com.nushop.assistant.constants;

public final class ProductSearchTestConstants {
    public static final String REPEATED_SKU = "LC-DR-RUS-S-157";
    public static final String CHEAPEST_FORMAL_TROUSERS_QUERY = "cheapest formal trousers in 32";
    public static final String CHEAPEST_FORMAL_TROUSER_SKU = "NE-TR-BEI-32-32-849";
    public static final String FORMAL_OCCASION = "formal";
    public static final String EXCLUSIVE_PRICE_QUERY = "shirt under 1250";
    public static final String INCLUSIVE_PRICE_QUERY = "shirt up to 1250";
    public static final String COMPACT_TROUSER_SIZE_QUERY = "trousers size 32x30 between 1500 and 2400";
    public static final String CONFLICTING_WAIST_QUERY = "trousers size 32x30 waist 34";
    public static final String CONFLICTING_PRICE_QUERY = "trousers between 1500 and 2400 under 2000";
    public static final String STRAIGHT_KURTA_QUERY = "straight cotton kurta size L";
    public static final String PRINTED_KURTA_QUERY = "printed kurta";
    public static final String PRINTED_DECORATION = "printed";
    public static final String SEQUIN_DRESS_QUERY = "sequin dress under 3000";
    public static final String SEQUIN_DECORATION = "sequin";
    public static final String DRESS_CATEGORY = "dresses";
    public static final String CONTRACTION_QUERY = "I'm looking for a navy shirt";
    public static final String EVERYDAY_WORDING_QUERY = "I want to order a navy blue shirt in L below ₹2,000";
    public static final String CATALOG_NAVY_COLOR = "Navy";
    public static final String LARGE_SIZE = "L";
    public static final String OFF_WHITE_KURTA_QUERY = "I'm looking for an off-white kurta size L";
    public static final String NORMALIZED_OFF_WHITE_COLOR = "off white";
    public static final String SLIM_STRIPED_SHIRTS_QUERY = "slim-fit striped shirts";
    public static final String SLIM_FIT = "slim";
    public static final String STRIPED_PATTERN = "striped";
    public static final String PRODUCT_SEARCH_INTENT = "Intent: product search";
    public static final String NAVY_FILTER = "color=navy";
    public static final String LARGE_SIZE_FILTER = "size=L";
    public static final String PRICE_FILTER = "price < 1500";
    public static final String HELP_INTENT = "Intent: help";
    public static final String AMBIGUOUS_PRODUCT_QUERY = "is this available in XL";
    public static final String PRODUCT_REFERENCE_PROMPT = "Which product";
    public static final String LOW_PRICE_PREFERENCE_QUERY = "white shirt but not the expensive ones";
    public static final String UNKNOWN_BUTTON_REQUIREMENT_QUERY = "blue shirt with gold buttons";
    public static final String EXCLUDED_EMBROIDERY_QUERY = "kurta but not embroidered";
    public static final String EMBROIDERED_DECORATION = "embroidered";
    public static final String CHEAPEST_TROUSERS_QUERY = "cheapest trousers";
    public static final String CHEAPEST_TROUSERS_UNDERSTOOD = "Understood: filters [category=trousers], preferences [lower price first]";
    public static final String CAPPED_TROUSERS_TOTAL = "Showing 5 of 115 matching in-stock variants.";
    public static final String CHAIN_FOLLOW_UP_QUERY = "chain: then show white";
    public static final String WHITE_ONLY_UNDERSTOOD = "Understood: filters [color=white], preferences []";
    public static final String FOLLOW_UP_NOTE = "Note: I read one message at a time, so constraints from earlier messages are not applied.";
    public static final String GREETING = "hi";
    public static final String NAVY_SHIRT_NO_MATCH_REPLY = """
            Understood: filters [category=shirts, color=navy, size=L, price < 1500], preferences []
            No in-stock variants match all stated constraints.
            Relaxing one constraint would match:
            - without color=navy: 21 in stock
            - without size=L: 8 in stock
            - without price < 1500: 6 in stock""";
    public static final String SHIRT_WITHOUT_COLOR_QUERY = "shirt in L under 1500";
    public static final String SHIRT_WITHOUT_SIZE_QUERY = "navy shirt under 1500";
    public static final String SHIRT_WITHOUT_PRICE_QUERY = "navy shirt in L";
    public static final String NAVY_WITHOUT_CATEGORY_QUERY = "navy in L under 1500";
    public static final String REQUEST_PROMPT = "Please tell me what you are looking for";

    private ProductSearchTestConstants() {
    }
}
