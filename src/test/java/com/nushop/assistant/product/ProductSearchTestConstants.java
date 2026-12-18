package com.nushop.assistant.product;

final class ProductSearchTestConstants {
    static final String REPEATED_SKU = "LC-DR-RUS-S-157";
    static final String CHEAPEST_FORMAL_TROUSERS_QUERY = "cheapest formal trousers in 32";
    static final String CHEAPEST_FORMAL_TROUSER_SKU = "NE-TR-BEI-32-32-849";
    static final String FORMAL_OCCASION = "formal";
    static final String EXCLUSIVE_PRICE_QUERY = "shirt under 1250";
    static final String INCLUSIVE_PRICE_QUERY = "shirt up to 1250";
    static final String COMPACT_TROUSER_SIZE_QUERY = "trousers size 32x30 between 1500 and 2400";
    static final String CONFLICTING_WAIST_QUERY = "trousers size 32x30 waist 34";
    static final String CONFLICTING_PRICE_QUERY = "trousers between 1500 and 2400 under 2000";
    static final String STRAIGHT_KURTA_QUERY = "straight cotton kurta size L";
    static final String PRINTED_KURTA_QUERY = "printed kurta";
    static final String PRINTED_DECORATION = "printed";
    static final String SEQUIN_DRESS_QUERY = "sequin dress under 3000";
    static final String SEQUIN_DECORATION = "sequin";
    static final String DRESS_CATEGORY = "dresses";
    static final String CONTRACTION_QUERY = "I'm looking for a navy shirt";
    static final String EVERYDAY_WORDING_QUERY = "I want to order a navy blue shirt in L below ₹2,000";
    static final String CATALOG_NAVY_COLOR = "Navy";
    static final String LARGE_SIZE = "L";
    static final String OFF_WHITE_KURTA_QUERY = "I'm looking for an off-white kurta size L";
    static final String NORMALIZED_OFF_WHITE_COLOR = "off white";
    static final String SLIM_STRIPED_SHIRTS_QUERY = "slim-fit striped shirts";
    static final String SLIM_FIT = "slim";
    static final String STRIPED_PATTERN = "striped";
    static final String PRODUCT_SEARCH_INTENT = "Intent: product search";
    static final String NAVY_FILTER = "color=navy";
    static final String LARGE_SIZE_FILTER = "size=L";
    static final String PRICE_FILTER = "price < 1500";
    static final String HELP_INTENT = "Intent: help";
    static final String AMBIGUOUS_PRODUCT_QUERY = "is this available in XL";
    static final String PRODUCT_REFERENCE_PROMPT = "Which product";
    static final String LOW_PRICE_PREFERENCE_QUERY = "white shirt but not the expensive ones";
    static final String UNKNOWN_BUTTON_REQUIREMENT_QUERY = "blue shirt with gold buttons";
    static final String EXCLUDED_EMBROIDERY_QUERY = "kurta but not embroidered";
    static final String EMBROIDERED_DECORATION = "embroidered";

    private ProductSearchTestConstants() {
    }
}
