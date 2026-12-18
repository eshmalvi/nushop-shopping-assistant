package com.nushop.assistant.product;

final class ProductQueryParserTestConstants {
    static final String COMBINED_FILTERS_QUERY = "cheapest off-white trousers size 32x30 between 1500 and 2400";
    static final String TROUSER_CATEGORY = "trousers";
    static final String SHIRT_WITH_NUMERIC_SIZE_QUERY = "shirt in 32";
    static final String UNRECOGNIZED_NUMERIC_SIZE = "32";
    static final String UNRECOGNIZED_PRICE_LIMIT = "under 2000";
    static final String UNRECOGNIZED_WAIST = "waist 34";
    static final String UNRECOGNIZED_BUTTON_REQUIREMENT = "gold buttons";

    private ProductQueryParserTestConstants() {
    }
}
