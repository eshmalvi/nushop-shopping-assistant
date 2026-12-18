package com.nushop.assistant.product;

import static com.nushop.assistant.product.ProductConstants.*;

final class ProductParsingConstants {
    static final String THOUSANDS_SEPARATOR_REGEX = "(?<=\\d),(?=\\d)";
    static final String REQUEST_PREFIX_REGEX = "^(?:i want to order|id like to buy|im looking for|can you show me)\\b";
    static final String NAVY_BLUE_REGEX = "\\bnavy[ -]blue\\b";
    static final String OFF_WHITE_ALIAS_REGEX = "\\boff-white\\b";
    static final String RUPEES_REGEX = "\\brupees?\\b|\\brs\\.?\\s*|₹";

    static final String BETWEEN_PRICE_REGEX = "\\bbetween\\s+(\\d+)\\s+and\\s+(\\d+)\\b";
    static final String MAX_PRICE_REGEX = "\\b(under|below|less than|" + UP_TO + "|" + AT_MOST + "|" + WITHIN
            + "|" + MAXIMUM + "|" + MAX + ")\\s*(?:of\\s*)?(\\d+)\\b";
    static final String MIN_PRICE_REGEX = "\\b(over|above|more than|" + AT_LEAST + "|" + MINIMUM + "|" + MIN
            + ")\\s*(?:of\\s*)?(\\d+)\\b";

    static final String CHEAPEST_TERMS = "(not (too |the )?(expensive|costly|pricey)|cheap(est)?|affordable)";
    static final String UNDERSTATED_TERMS = "not (too )?flashy";
    private static final String DECORATION_TERMS = "(embroidered|" + SEQUIN + "|" + BEADED + ")";
    static final String EXCLUDED_DECORATION_REGEX = "\\b(?:not|without|no)\\s+" + DECORATION_TERMS + "\\b";
    static final String DECORATION_REGEX = "\\b" + DECORATION_TERMS + "\\b";

    static final String SLEEVELESS = "sleeveless";
    static final char SLEEVE_WORD_SEPARATOR = '-';
    static final String SLEEVE_REGEX = "\\b(" + SLEEVELESS + "|(half|full|three[- ]quarter|puff)[ -]+sleeves?)\\b";
    static final String OCCASION_REGEX = "\\b(smart casual|formal|casual|" + FESTIVE + "|office|party|daily)\\b";
    static final String FIT_REGEX = "\\b(slim|relaxed|regular|tapered|straight)(?:[ -]+fit)?\\b";
    static final String PATTERN_REGEX = "\\b(striped|checked|printed|solid)\\b";
    static final String DIMENSIONS_REGEX = "\\b(?:size\\s*)?(\\d+)\\s*[x×]\\s*(\\d+)\\b";
    static final String WAIST_REGEX = "\\b(?:waist\\s*|w)(\\d+)\\b";
    static final String INSEAM_REGEX = "\\binseam\\s*(\\d+)\\b";
    static final String SIZE_REGEX = "\\b(?:size\\s*)?(xxl|xl|xs|s|m|l)\\b";
    static final String BARE_WAIST_REGEX = "\\b(?:size\\s*|in\\s+)(\\d+)\\b";
    static final String FILLER_WORDS_REGEX = "\\b(show|find|give|me|a|an|the|some|something|any|i|want|need|looking|for|"
            + "please|in|with|and|but|is|available|buy|buyable|stock|instock|only|ones|one|item|items|clothes|"
            + "clothing|products?|sort|by|price|from|to)\\b";
    static final String NON_ALPHANUMERIC_REGEX = "[^a-z0-9]+";

    private ProductParsingConstants() {
    }
}
