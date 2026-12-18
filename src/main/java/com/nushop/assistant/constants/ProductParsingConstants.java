package com.nushop.assistant.constants;

import static com.nushop.assistant.constants.ProductConstants.AT_LEAST;
import static com.nushop.assistant.constants.ProductConstants.AT_MOST;
import static com.nushop.assistant.constants.ProductConstants.BEADED;
import static com.nushop.assistant.constants.ProductConstants.CATEGORIES;
import static com.nushop.assistant.constants.ProductConstants.COLORS;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_PREFIX_REGEX;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_SUFFIX_REGEX;
import static com.nushop.assistant.constants.ProductConstants.Category;
import static com.nushop.assistant.constants.ProductConstants.FESTIVE;
import static com.nushop.assistant.constants.ProductConstants.MATERIALS;
import static com.nushop.assistant.constants.ProductConstants.MAX;
import static com.nushop.assistant.constants.ProductConstants.MAXIMUM;
import static com.nushop.assistant.constants.ProductConstants.MIN;
import static com.nushop.assistant.constants.ProductConstants.MINIMUM;
import static com.nushop.assistant.constants.ProductConstants.SEQUIN;
import static com.nushop.assistant.constants.ProductConstants.UP_TO;
import static com.nushop.assistant.constants.ProductConstants.WEDDING;
import static com.nushop.assistant.constants.ProductConstants.WITHIN;
import static com.nushop.assistant.constants.ProductConstants.WORD_BOUNDARY_REGEX;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class ProductParsingConstants {
    public static final Pattern THOUSANDS_SEPARATOR_PATTERN = Pattern.compile("(?<=\\d),(?=\\d)");
    public static final Pattern REQUEST_PREFIX_PATTERN = Pattern.compile("^(?:i want to order|id like to buy|im looking for|can you show me)\\b");
    public static final Pattern NAVY_BLUE_PATTERN = Pattern.compile("\\bnavy[ -]blue\\b");
    public static final Pattern OFF_WHITE_ALIAS_PATTERN = Pattern.compile("\\boff-white\\b");
    public static final Pattern RUPEES_PATTERN = Pattern.compile("\\brupees?\\b|\\brs\\.?\\s*|₹");

    public static final Pattern BETWEEN_PRICE_PATTERN = Pattern.compile("\\bbetween\\s+(\\d+)\\s+and\\s+(\\d+)\\b");
    public static final Pattern MAX_PRICE_PATTERN = Pattern.compile("\\b(under|below|less than|" + UP_TO + "|" + AT_MOST + "|" + WITHIN
            + "|" + MAXIMUM + "|" + MAX + ")\\s*(?:of\\s*)?(\\d+)\\b");
    public static final Pattern MIN_PRICE_PATTERN = Pattern.compile("\\b(over|above|more than|" + AT_LEAST + "|" + MINIMUM + "|" + MIN
            + ")\\s*(?:of\\s*)?(\\d+)\\b");

    public static final String CHEAPEST_TERMS = "(not (too |the )?(expensive|costly|pricey)|cheap(est)?|affordable)";
    public static final String UNDERSTATED_TERMS = "not (too )?flashy";
    private static final String DECORATION_TERMS = "(embroidered|" + SEQUIN + "|" + BEADED + ")";
    public static final Pattern EXCLUDED_DECORATION_PATTERN = Pattern.compile("\\b(?:not|without|no)\\s+" + DECORATION_TERMS + "\\b");
    public static final Pattern DECORATION_PATTERN = Pattern.compile("\\b" + DECORATION_TERMS + "\\b");

    public static final String SLEEVELESS = "sleeveless";
    public static final char SLEEVE_WORD_SEPARATOR = '-';
    public static final Pattern SLEEVE_PATTERN = Pattern.compile("\\b(" + SLEEVELESS + "|(half|full|three[- ]quarter|puff)[ -]+sleeves?)\\b");
    public static final Pattern OCCASION_PATTERN = Pattern.compile("\\b(smart casual|formal|casual|" + FESTIVE + "|office|party|daily)\\b");
    public static final Pattern FIT_PATTERN = Pattern.compile("\\b(slim|relaxed|regular|tapered|straight)(?:[ -]+fit)?\\b");
    public static final Pattern PATTERN_PATTERN = Pattern.compile("\\b(striped|checked|printed|solid)\\b");
    public static final Pattern DIMENSIONS_PATTERN = Pattern.compile("\\b(?:size\\s*)?(\\d+)\\s*[x×]\\s*(\\d+)\\b");
    public static final Pattern WAIST_PATTERN = Pattern.compile("\\b(?:waist\\s*(?:size\\s*)?|w)(\\d+)\\b");
    public static final Pattern TRAILING_WAIST_PATTERN = Pattern.compile("\\b(\\d+)\\s*(?:inch(?:es)?\\s*)?waist\\b(?!\\s*\\d)");
    public static final Pattern INSEAM_PATTERN = Pattern.compile("\\binseam\\s*(\\d+)\\b");
    public static final Pattern SIZE_PATTERN = Pattern.compile("\\b(?:size\\s*)?(extra large|extra small|xxl|xl|xs|small|medium|large|s|m|l)\\b");
    public static final Map<String, String> SIZE_WORDS = Map.of("extra small", "XS", "small", "S", "medium", "M",
            "large", "L", "extra large", "XL");
    public static final Pattern BARE_WAIST_PATTERN = Pattern.compile("\\b(?:size\\s*|in\\s+)(\\d+)\\b");
    public static final Pattern FILLER_WORDS_PATTERN = Pattern.compile("\\b(show|find|give|me|a|an|the|some|something|any|i|want|need|looking|for|"
            + "please|in|with|and|but|is|available|buy|buyable|stock|instock|only|ones|one|item|items|clothes|"
            + "clothing|products?|sort|by|price|from|to|then|actually|also|instead|now|just|ok|okay|hi|hello|hey|"
            + "thanks|thank|do|you|your|have|got|can|could|would|like|get|see|sell|there|are|what|how|about|all)\\b");
    public static final Pattern NON_ALPHANUMERIC_PATTERN = Pattern.compile("[^a-z0-9]+");

    public static final Map<String, Pattern> CONTAINS_TERM_PATTERNS = compileTerms(CONTAINS_WORD_PREFIX_REGEX, CONTAINS_WORD_SUFFIX_REGEX);
    public static final Map<String, Pattern> WHOLE_TERM_PATTERNS = compileTerms(WORD_BOUNDARY_REGEX, WORD_BOUNDARY_REGEX);

    private static Map<String, Pattern> compileTerms(String prefix, String suffix) {
        List<String> terms = new ArrayList<>(List.of(CHEAPEST_TERMS, UNDERSTATED_TERMS, WEDDING));
        for (Category category : CATEGORIES) terms.add(category.pattern());
        terms.addAll(COLORS);
        terms.addAll(MATERIALS);
        Map<String, Pattern> patterns = new HashMap<>();
        for (String term : terms) patterns.put(term, Pattern.compile(prefix + term + suffix));
        return Map.copyOf(patterns);
    }

    private ProductParsingConstants() {
    }
}
