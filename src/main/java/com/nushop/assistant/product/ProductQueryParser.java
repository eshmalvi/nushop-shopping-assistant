package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.AT_LEAST;
import static com.nushop.assistant.constants.ProductConstants.AT_MOST;
import static com.nushop.assistant.constants.ProductConstants.CATEGORIES;
import static com.nushop.assistant.constants.ProductConstants.COLORS;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_PREFIX_REGEX;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_SUFFIX_REGEX;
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
import static com.nushop.assistant.constants.ProductConstants.WORD_BOUNDARY_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.BARE_WAIST_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.BETWEEN_PRICE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.CHEAPEST_TERMS;
import static com.nushop.assistant.constants.ProductParsingConstants.DECORATION_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.DIMENSIONS_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.EXCLUDED_DECORATION_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.FILLER_WORDS_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.FIT_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.INSEAM_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.MAX_PRICE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.MIN_PRICE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.NAVY_BLUE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.NON_ALPHANUMERIC_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.OCCASION_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.OFF_WHITE_ALIAS_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.PATTERN_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.REQUEST_PREFIX_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.RUPEES_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.SIZE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVELESS;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVE_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.SLEEVE_WORD_SEPARATOR;
import static com.nushop.assistant.constants.ProductParsingConstants.THOUSANDS_SEPARATOR_REGEX;
import static com.nushop.assistant.constants.ProductParsingConstants.UNDERSTATED_TERMS;
import static com.nushop.assistant.constants.ProductParsingConstants.WAIST_REGEX;
import static com.nushop.assistant.constants.TextConstants.APOSTROPHES_REGEX;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.SPACE;
import static com.nushop.assistant.constants.TextConstants.SPACE_CHARACTER;
import static com.nushop.assistant.constants.TextConstants.WHITESPACE_REGEX;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
        String normalized = message.toLowerCase(Locale.ROOT).replaceAll(THOUSANDS_SEPARATOR_REGEX, EMPTY_TEXT);
        normalized = normalized.replaceAll(APOSTROPHES_REGEX, EMPTY_TEXT).replaceAll(WHITESPACE_REGEX, SPACE).trim();
        normalized = normalized.replaceFirst(REQUEST_PREFIX_REGEX, EMPTY_TEXT);
        normalized = normalized.replaceAll(NAVY_BLUE_REGEX, NAVY).replaceAll(OFF_WHITE_ALIAS_REGEX, OFF_WHITE);
        return normalized.replaceAll(RUPEES_REGEX, SPACE);
    }

    private String extractPriceLimits(String remainingText, ProductQuery query) {
        Matcher priceRange = Pattern.compile(BETWEEN_PRICE_REGEX).matcher(remainingText);
        if (priceRange.find()) {
            query.minPrice = Integer.parseInt(priceRange.group(1));
            query.maxPrice = Integer.parseInt(priceRange.group(2));
            query.minInclusive = true;
            query.maxInclusive = true;
            remainingText = priceRange.replaceFirst(SPACE);
        }
        Matcher upperLimit = Pattern.compile(MAX_PRICE_REGEX).matcher(remainingText);
        if (query.maxPrice == null && upperLimit.find()) {
            query.maxPrice = Integer.parseInt(upperLimit.group(2));
            query.maxInclusive = switch (upperLimit.group(1)) {
                case UP_TO, AT_MOST, WITHIN, MAXIMUM, MAX -> true;
                default -> false;
            };
            remainingText = upperLimit.replaceFirst(SPACE);
        }
        Matcher lowerLimit = Pattern.compile(MIN_PRICE_REGEX).matcher(remainingText);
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
        Matcher excludedDecoration = Pattern.compile(EXCLUDED_DECORATION_REGEX).matcher(remainingText);
        if (excludedDecoration.find()) {
            query.excludedDecoration = excludedDecoration.group(1);
            remainingText = excludedDecoration.replaceFirst(SPACE);
        }
        Matcher requiredDecoration = Pattern.compile(DECORATION_REGEX).matcher(remainingText);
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
        Matcher sleeve = Pattern.compile(SLEEVE_REGEX).matcher(remainingText);
        if (sleeve.find()) {
            query.sleeve = sleeve.group(2) == null
                    ? SLEEVELESS : sleeve.group(2).replace(SPACE_CHARACTER, SLEEVE_WORD_SEPARATOR);
            remainingText = sleeve.replaceFirst(SPACE);
        }
        Matcher occasion = Pattern.compile(OCCASION_REGEX).matcher(remainingText);
        if (occasion.find()) {
            query.occasion = occasion.group(1);
            remainingText = occasion.replaceFirst(SPACE);
        }
        Matcher fit = Pattern.compile(FIT_REGEX).matcher(remainingText);
        if (fit.find()) {
            query.fit = fit.group(1);
            remainingText = fit.replaceFirst(SPACE);
        }
        Matcher pattern = Pattern.compile(PATTERN_REGEX).matcher(remainingText);
        if (pattern.find()) {
            query.pattern = pattern.group(1);
            remainingText = pattern.replaceFirst(SPACE);
        }
        return remainingText;
    }

    private String extractSizeFilters(String remainingText, ProductQuery query) {
        boolean isTrouserQuery = TROUSERS.equals(query.category);
        if (isTrouserQuery) {
            Matcher waistAndInseam = Pattern.compile(DIMENSIONS_REGEX).matcher(remainingText);
            if (waistAndInseam.find()) {
                query.waist = Integer.parseInt(waistAndInseam.group(1));
                query.inseam = Integer.parseInt(waistAndInseam.group(2));
                remainingText = waistAndInseam.replaceFirst(SPACE);
            }
        }
        Matcher explicitWaist = Pattern.compile(WAIST_REGEX).matcher(remainingText);
        if (query.waist == null && explicitWaist.find()) {
            query.waist = Integer.parseInt(explicitWaist.group(1));
            remainingText = explicitWaist.replaceFirst(SPACE);
        }
        Matcher explicitInseam = Pattern.compile(INSEAM_REGEX).matcher(remainingText);
        if (query.inseam == null && explicitInseam.find()) {
            query.inseam = Integer.parseInt(explicitInseam.group(1));
            remainingText = explicitInseam.replaceFirst(SPACE);
        }
        Matcher letterSize = Pattern.compile(SIZE_REGEX).matcher(remainingText);
        if (letterSize.find()) {
            query.size = letterSize.group(1).toUpperCase(Locale.ROOT);
            remainingText = letterSize.replaceFirst(SPACE);
        }
        if (isTrouserQuery && query.waist == null) {
            Matcher numericTrouserSize = Pattern.compile(BARE_WAIST_REGEX).matcher(remainingText);
            if (numericTrouserSize.find()) {
                query.waist = Integer.parseInt(numericTrouserSize.group(1));
                remainingText = numericTrouserSize.replaceFirst(SPACE);
            }
        }
        return remainingText;
    }

    private void flagUnrecognizedText(String remainingText, ProductQuery query) {
        String unrecognizedText = remainingText.replaceAll(FILLER_WORDS_REGEX, SPACE)
                .replaceAll(NON_ALPHANUMERIC_REGEX, SPACE).trim();
        if (!unrecognizedText.isEmpty() && query.unsupported == null) query.unsupported = unrecognizedText;
    }

    private boolean containsWholeTerm(String text, String termRegex) {
        return text.matches(CONTAINS_WORD_PREFIX_REGEX + termRegex + CONTAINS_WORD_SUFFIX_REGEX);
    }

    private String removeWholeTermMatches(String text, String termRegex) {
        return text.replaceAll(WORD_BOUNDARY_REGEX + termRegex + WORD_BOUNDARY_REGEX, SPACE);
    }
}
