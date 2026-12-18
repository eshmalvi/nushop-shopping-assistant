package com.nushop.assistant.constants;

import static com.nushop.assistant.constants.ProductConstants.AT_LEAST;
import static com.nushop.assistant.constants.ProductConstants.AT_MOST;
import static com.nushop.assistant.constants.ProductConstants.BEADED;
import static com.nushop.assistant.constants.ProductConstants.FESTIVE;
import static com.nushop.assistant.constants.ProductConstants.MAX;
import static com.nushop.assistant.constants.ProductConstants.MAXIMUM;
import static com.nushop.assistant.constants.ProductConstants.MIN;
import static com.nushop.assistant.constants.ProductConstants.MINIMUM;
import static com.nushop.assistant.constants.ProductConstants.SEQUIN;
import static com.nushop.assistant.constants.ProductConstants.UP_TO;
import static com.nushop.assistant.constants.ProductConstants.WITHIN;

public final class ProductParsingConstants {
    public static final String THOUSANDS_SEPARATOR_REGEX = "(?<=\\d),(?=\\d)";
    public static final String REQUEST_PREFIX_REGEX = "^(?:i want to order|id like to buy|im looking for|can you show me)\\b";
    public static final String NAVY_BLUE_REGEX = "\\bnavy[ -]blue\\b";
    public static final String OFF_WHITE_ALIAS_REGEX = "\\boff-white\\b";
    public static final String RUPEES_REGEX = "\\brupees?\\b|\\brs\\.?\\s*|₹";

    public static final String BETWEEN_PRICE_REGEX = "\\bbetween\\s+(\\d+)\\s+and\\s+(\\d+)\\b";
    public static final String MAX_PRICE_REGEX = "\\b(under|below|less than|" + UP_TO + "|" + AT_MOST + "|" + WITHIN
            + "|" + MAXIMUM + "|" + MAX + ")\\s*(?:of\\s*)?(\\d+)\\b";
    public static final String MIN_PRICE_REGEX = "\\b(over|above|more than|" + AT_LEAST + "|" + MINIMUM + "|" + MIN
            + ")\\s*(?:of\\s*)?(\\d+)\\b";

    public static final String CHEAPEST_TERMS = "(not (too |the )?(expensive|costly|pricey)|cheap(est)?|affordable)";
    public static final String UNDERSTATED_TERMS = "not (too )?flashy";
    private static final String DECORATION_TERMS = "(embroidered|" + SEQUIN + "|" + BEADED + ")";
    public static final String EXCLUDED_DECORATION_REGEX = "\\b(?:not|without|no)\\s+" + DECORATION_TERMS + "\\b";
    public static final String DECORATION_REGEX = "\\b" + DECORATION_TERMS + "\\b";

    public static final String SLEEVELESS = "sleeveless";
    public static final char SLEEVE_WORD_SEPARATOR = '-';
    public static final String SLEEVE_REGEX = "\\b(" + SLEEVELESS + "|(half|full|three[- ]quarter|puff)[ -]+sleeves?)\\b";
    public static final String OCCASION_REGEX = "\\b(smart casual|formal|casual|" + FESTIVE + "|office|party|daily)\\b";
    public static final String FIT_REGEX = "\\b(slim|relaxed|regular|tapered|straight)(?:[ -]+fit)?\\b";
    public static final String PATTERN_REGEX = "\\b(striped|checked|printed|solid)\\b";
    public static final String DIMENSIONS_REGEX = "\\b(?:size\\s*)?(\\d+)\\s*[x×]\\s*(\\d+)\\b";
    public static final String WAIST_REGEX = "\\b(?:waist\\s*|w)(\\d+)\\b";
    public static final String INSEAM_REGEX = "\\binseam\\s*(\\d+)\\b";
    public static final String SIZE_REGEX = "\\b(?:size\\s*)?(xxl|xl|xs|s|m|l)\\b";
    public static final String BARE_WAIST_REGEX = "\\b(?:size\\s*|in\\s+)(\\d+)\\b";
    public static final String FILLER_WORDS_REGEX = "\\b(show|find|give|me|a|an|the|some|something|any|i|want|need|looking|for|"
            + "please|in|with|and|but|is|available|buy|buyable|stock|instock|only|ones|one|item|items|clothes|"
            + "clothing|products?|sort|by|price|from|to)\\b";
    public static final String NON_ALPHANUMERIC_REGEX = "[^a-z0-9]+";

    private ProductParsingConstants() {
    }
}
