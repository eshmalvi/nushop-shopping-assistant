package com.nushop.assistant.constants;

public final class ProductQueryParserTestConstants {
    public static final String COMBINED_FILTERS_QUERY = "cheapest off-white trousers size 32x30 between 1500 and 2400";
    public static final String TROUSER_CATEGORY = "trousers";
    public static final String SHIRT_WITH_NUMERIC_SIZE_QUERY = "shirt in 32";
    public static final String UNRECOGNIZED_NUMERIC_SIZE = "32";
    public static final String UNRECOGNIZED_PRICE_LIMIT = "under 2000";
    public static final String UNRECOGNIZED_WAIST = "waist 34";
    public static final String UNRECOGNIZED_BUTTON_REQUIREMENT = "gold buttons";
    public static final String SIZE_WORD_QUERY = "shirts under 1500 in large";
    public static final String EXTRA_LARGE_QUERY = "extra large kurta";
    public static final String EXTRA_LARGE_SIZE = "XL";
    public static final String TRAILING_WAIST_QUERY = "i need trousers 32 waist";
    public static final String AMBIGUOUS_DIMENSIONS_QUERY = "trousers 34 waist 32 inseam";
    public static final String CONVERSATIONAL_QUERY = "do you have any red dresses?";
    public static final String RED_COLOR = "red";
    public static final String FOLLOW_UP_QUERY = "actually in waist 30";
    public static final String UNSOLD_CATEGORY_QUERY = "do you sell shoes";
    public static final String UNRECOGNIZED_CATEGORY = "shoes";
    public static final String MISSPELLED_QUERY = "navy shrit in L";
    public static final String UNRECOGNIZED_MISSPELLING = "shrit";

    private ProductQueryParserTestConstants() {
    }
}
