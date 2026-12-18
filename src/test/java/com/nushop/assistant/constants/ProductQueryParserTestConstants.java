package com.nushop.assistant.constants;

public final class ProductQueryParserTestConstants {
    public static final String COMBINED_FILTERS_QUERY = "cheapest off-white trousers size 32x30 between 1500 and 2400";
    public static final String TROUSER_CATEGORY = "trousers";
    public static final String SHIRT_WITH_NUMERIC_SIZE_QUERY = "shirt in 32";
    public static final String UNRECOGNIZED_NUMERIC_SIZE = "32";
    public static final String UNRECOGNIZED_PRICE_LIMIT = "under 2000";
    public static final String UNRECOGNIZED_WAIST = "waist 34";
    public static final String UNRECOGNIZED_BUTTON_REQUIREMENT = "gold buttons";

    private ProductQueryParserTestConstants() {
    }
}
