package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.AT_LEAST;
import static com.nushop.assistant.constants.ProductConstants.AT_MOST;
import static com.nushop.assistant.constants.ProductConstants.CATEGORIES;
import static com.nushop.assistant.constants.ProductConstants.COLORS;
import static com.nushop.assistant.constants.ProductConstants.Category;
import static com.nushop.assistant.constants.ProductConstants.MATERIALS;
import static com.nushop.assistant.constants.ProductConstants.MAX;
import static com.nushop.assistant.constants.ProductConstants.MAXIMUM;
import static com.nushop.assistant.constants.ProductConstants.MIN;
import static com.nushop.assistant.constants.ProductConstants.MINIMUM;
import static com.nushop.assistant.constants.ProductConstants.MULTIPLE_CATEGORIES;
import static com.nushop.assistant.constants.ProductConstants.MULTIPLE_COLORS;
import static com.nushop.assistant.constants.ProductConstants.MULTIPLE_MATERIALS;
import static com.nushop.assistant.constants.ProductConstants.NAVY;
import static com.nushop.assistant.constants.ProductConstants.OFF_WHITE;
import static com.nushop.assistant.constants.ProductConstants.TROUSERS;
import static com.nushop.assistant.constants.ProductConstants.UP_TO;
import static com.nushop.assistant.constants.ProductConstants.WEDDING;
import static com.nushop.assistant.constants.ProductConstants.WITHIN;
import static com.nushop.assistant.constants.ProductParsingConstants.BARE_WAIST_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.BETWEEN_PRICE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.CHEAPEST_TERMS;
import static com.nushop.assistant.constants.ProductParsingConstants.CONTAINS_TERM_PATTERNS;
import static com.nushop.assistant.constants.ProductParsingConstants.DECORATION_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.DIMENSIONS_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.EXCLUDED_DECORATION_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.FILLER_WORDS_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.FIT_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.INSEAM_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.MAX_PRICE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.MIN_PRICE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.NAVY_BLUE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.NON_ALPHANUMERIC_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.OCCASION_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.OFF_WHITE_ALIAS_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.PATTERN_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.REQUEST_PREFIX_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.RUPEES_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.SIZE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.SIZE_WORDS;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVELESS;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVE_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVE_WORD_SEPARATOR;
import static com.nushop.assistant.constants.ProductParsingConstants.THOUSANDS_SEPARATOR_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.TRAILING_WAIST_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.UNDERSTATED_TERMS;
import static com.nushop.assistant.constants.ProductParsingConstants.WAIST_PATTERN;
import static com.nushop.assistant.constants.ProductParsingConstants.WHOLE_TERM_PATTERNS;
import static com.nushop.assistant.constants.TextConstants.APOSTROPHES_PATTERN;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.SPACE;
import static com.nushop.assistant.constants.TextConstants.SPACE_CHARACTER;
import static com.nushop.assistant.constants.TextConstants.WHITESPACE_PATTERN;

import java.util.Locale;
import java.util.regex.Matcher;
import org.springframework.stereotype.Component;

@Component
public class ProductQueryParser {
    public ProductQuery parse(String message) {
        ProductQuery query = new ProductQuery();
        String remainingText = normalizeMessage(message);
        remainingText = extractPriceLimits(remainingText, query);
        remainingText = extractRankingPreferences(remainingText, query);
        remainingText = extractDecorationFilters(remainingText, query);
        remainingText = extractCategory(remainingText, query);
        remainingText = extractProductAttributes(remainingText, query);
        remainingText = extractSizeFilters(remainingText, query);
        flagUnrecognizedText(remainingText, query);
        return query;
    }

    private String normalizeMessage(String message) {
        String normalized = THOUSANDS_SEPARATOR_PATTERN.matcher(message.toLowerCase(Locale.ROOT)).replaceAll(EMPTY_TEXT);
        normalized = APOSTROPHES_PATTERN.matcher(normalized).replaceAll(EMPTY_TEXT);
        normalized = WHITESPACE_PATTERN.matcher(normalized).replaceAll(SPACE).trim();
        normalized = REQUEST_PREFIX_PATTERN.matcher(normalized).replaceFirst(EMPTY_TEXT);
        normalized = NAVY_BLUE_PATTERN.matcher(normalized).replaceAll(NAVY);
        normalized = OFF_WHITE_ALIAS_PATTERN.matcher(normalized).replaceAll(OFF_WHITE);
        return RUPEES_PATTERN.matcher(normalized).replaceAll(SPACE);
    }

    private String extractPriceLimits(String remainingText, ProductQuery query) {
        Matcher priceRange = BETWEEN_PRICE_PATTERN.matcher(remainingText);
        if (priceRange.find()) {
            query.minPrice = Integer.parseInt(priceRange.group(1));
            query.maxPrice = Integer.parseInt(priceRange.group(2));
            query.minInclusive = true;
            query.maxInclusive = true;
            remainingText = priceRange.replaceFirst(SPACE);
        }
        Matcher upperLimit = MAX_PRICE_PATTERN.matcher(remainingText);
        if (query.maxPrice == null && upperLimit.find()) {
            query.maxPrice = Integer.parseInt(upperLimit.group(2));
            query.maxInclusive = switch (upperLimit.group(1)) {
                case UP_TO, AT_MOST, WITHIN, MAXIMUM, MAX -> true;
                default -> false;
            };
            remainingText = upperLimit.replaceFirst(SPACE);
        }
        Matcher lowerLimit = MIN_PRICE_PATTERN.matcher(remainingText);
        if (query.minPrice == null && lowerLimit.find()) {
            query.minPrice = Integer.parseInt(lowerLimit.group(2));
            query.minInclusive = switch (lowerLimit.group(1)) {
                case AT_LEAST, MINIMUM, MIN -> true;
                default -> false;
            };
            remainingText = lowerLimit.replaceFirst(SPACE);
        }
        return remainingText;
    }

    private String extractRankingPreferences(String remainingText, ProductQuery query) {
        if (containsWholeTerm(remainingText, CHEAPEST_TERMS)) {
            query.cheapest = true;
            remainingText = removeWholeTermMatches(remainingText, CHEAPEST_TERMS);
        }
        if (containsWholeTerm(remainingText, UNDERSTATED_TERMS)) {
            query.understatedPreference = true;
            remainingText = removeWholeTermMatches(remainingText, UNDERSTATED_TERMS);
        }
        if (containsWholeTerm(remainingText, WEDDING)) {
            query.weddingPreference = true;
            remainingText = removeWholeTermMatches(remainingText, WEDDING);
        }
        return remainingText;
    }

    private String extractDecorationFilters(String remainingText, ProductQuery query) {
        // Consume the exclusion first so its decoration is not read as a requirement.
        Matcher excludedDecoration = EXCLUDED_DECORATION_PATTERN.matcher(remainingText);
        if (excludedDecoration.find()) {
            query.excludedDecoration = excludedDecoration.group(1);
            remainingText = excludedDecoration.replaceFirst(SPACE);
        }
        Matcher requiredDecoration = DECORATION_PATTERN.matcher(remainingText);
        if (requiredDecoration.find()) {
            query.decoration = requiredDecoration.group(1);
            remainingText = requiredDecoration.replaceFirst(SPACE);
        }
        return remainingText;
    }

    private String extractCategory(String remainingText, ProductQuery query) {
        for (Category category : CATEGORIES) {
            if (containsWholeTerm(remainingText, category.pattern())) {
                if (query.category != null) query.unsupported = MULTIPLE_CATEGORIES;
                query.category = category.name();
                remainingText = removeWholeTermMatches(remainingText, category.pattern());
            }
        }
        return remainingText;
    }

    private String extractProductAttributes(String remainingText, ProductQuery query) {
        for (String color : COLORS) {
            if (containsWholeTerm(remainingText, color)) {
                if (query.color != null) query.unsupported = MULTIPLE_COLORS;
                query.color = color;
                remainingText = removeWholeTermMatches(remainingText, color);
            }
        }
        for (String material : MATERIALS) {
            if (containsWholeTerm(remainingText, material)) {
                if (query.material != null) query.unsupported = MULTIPLE_MATERIALS;
                query.material = material;
                remainingText = removeWholeTermMatches(remainingText, material);
            }
        }
        Matcher sleeve = SLEEVE_PATTERN.matcher(remainingText);
        if (sleeve.find()) {
            query.sleeve = sleeve.group(2) == null
                    ? SLEEVELESS : sleeve.group(2).replace(SPACE_CHARACTER, SLEEVE_WORD_SEPARATOR);
            remainingText = sleeve.replaceFirst(SPACE);
        }
        Matcher occasion = OCCASION_PATTERN.matcher(remainingText);
        if (occasion.find()) {
            query.occasion = occasion.group(1);
            remainingText = occasion.replaceFirst(SPACE);
        }
        Matcher fit = FIT_PATTERN.matcher(remainingText);
        if (fit.find()) {
            query.fit = fit.group(1);
            remainingText = fit.replaceFirst(SPACE);
        }
        Matcher pattern = PATTERN_PATTERN.matcher(remainingText);
        if (pattern.find()) {
            query.pattern = pattern.group(1);
            remainingText = pattern.replaceFirst(SPACE);
        }
        return remainingText;
    }

    private String extractSizeFilters(String remainingText, ProductQuery query) {
        boolean isTrouserQuery = TROUSERS.equals(query.category);
        if (isTrouserQuery) {
            Matcher waistAndInseam = DIMENSIONS_PATTERN.matcher(remainingText);
            if (waistAndInseam.find()) {
                query.waist = Integer.parseInt(waistAndInseam.group(1));
                query.inseam = Integer.parseInt(waistAndInseam.group(2));
                remainingText = waistAndInseam.replaceFirst(SPACE);
            }
        }
        Matcher explicitWaist = WAIST_PATTERN.matcher(remainingText);
        if (query.waist == null && explicitWaist.find()) {
            query.waist = Integer.parseInt(explicitWaist.group(1));
            remainingText = explicitWaist.replaceFirst(SPACE);
        }
        // Not when another number follows, so "34 waist 32 inseam" is flagged rather than guessed.
        Matcher trailingWaist = TRAILING_WAIST_PATTERN.matcher(remainingText);
        if (query.waist == null && trailingWaist.find()) {
            query.waist = Integer.parseInt(trailingWaist.group(1));
            remainingText = trailingWaist.replaceFirst(SPACE);
        }
        Matcher explicitInseam = INSEAM_PATTERN.matcher(remainingText);
        if (query.inseam == null && explicitInseam.find()) {
            query.inseam = Integer.parseInt(explicitInseam.group(1));
            remainingText = explicitInseam.replaceFirst(SPACE);
        }
        Matcher letterSize = SIZE_PATTERN.matcher(remainingText);
        if (letterSize.find()) {
            query.size = SIZE_WORDS.getOrDefault(letterSize.group(1), letterSize.group(1).toUpperCase(Locale.ROOT));
            remainingText = letterSize.replaceFirst(SPACE);
        }
        if (isTrouserQuery && query.waist == null) {
            Matcher numericTrouserSize = BARE_WAIST_PATTERN.matcher(remainingText);
            if (numericTrouserSize.find()) {
                query.waist = Integer.parseInt(numericTrouserSize.group(1));
                remainingText = numericTrouserSize.replaceFirst(SPACE);
            }
        }
        return remainingText;
    }

    private void flagUnrecognizedText(String remainingText, ProductQuery query) {
        String unrecognizedText = FILLER_WORDS_PATTERN.matcher(remainingText).replaceAll(SPACE);
        unrecognizedText = NON_ALPHANUMERIC_PATTERN.matcher(unrecognizedText).replaceAll(SPACE).trim();
        if (!unrecognizedText.isEmpty() && query.unsupported == null) query.unsupported = unrecognizedText;
    }

    private boolean containsWholeTerm(String text, String termRegex) {
        return CONTAINS_TERM_PATTERNS.get(termRegex).matcher(text).matches();
    }

    private String removeWholeTermMatches(String text, String termRegex) {
        return WHOLE_TERM_PATTERNS.get(termRegex).matcher(text).replaceAll(SPACE);
    }
}
