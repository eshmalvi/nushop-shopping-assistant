package com.nushop.assistant.product;

import static com.nushop.assistant.TextConstants.*;
import static com.nushop.assistant.product.ProductConstants.*;
import static com.nushop.assistant.product.ProductParsingConstants.*;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ProductQueryParser {
    public ProductQuery parse(String message) {
        ProductQuery query = new ProductQuery();
        String text = message.toLowerCase(Locale.ROOT).replaceAll(THOUSANDS_SEPARATOR_REGEX, EMPTY_TEXT);
        text = text.replaceAll(APOSTROPHES_REGEX, EMPTY_TEXT).replaceAll(WHITESPACE_REGEX, SPACE).trim();
        text = text.replaceFirst(REQUEST_PREFIX_REGEX, EMPTY_TEXT);
        text = text.replaceAll(NAVY_BLUE_REGEX, NAVY).replaceAll(OFF_WHITE_ALIAS_REGEX, OFF_WHITE);
        text = text.replaceAll(RUPEES_REGEX, SPACE);

        Matcher between = Pattern.compile(BETWEEN_PRICE_REGEX).matcher(text);
        if (between.find()) {
            query.minPrice = Integer.parseInt(between.group(1));
            query.maxPrice = Integer.parseInt(between.group(2));
            query.minInclusive = true;
            query.maxInclusive = true;
            text = between.replaceFirst(SPACE);
        }
        Matcher max = Pattern.compile(MAX_PRICE_REGEX).matcher(text);
        if (query.maxPrice == null && max.find()) {
            query.maxPrice = Integer.parseInt(max.group(2));
            query.maxInclusive = switch (max.group(1)) {
                case UP_TO, AT_MOST, WITHIN, MAXIMUM, MAX -> true;
                default -> false;
            };
            text = max.replaceFirst(SPACE);
        }
        Matcher min = Pattern.compile(MIN_PRICE_REGEX).matcher(text);
        if (query.minPrice == null && min.find()) {
            query.minPrice = Integer.parseInt(min.group(2));
            query.minInclusive = switch (min.group(1)) {
                case AT_LEAST, MINIMUM, MIN -> true;
                default -> false;
            };
            text = min.replaceFirst(SPACE);
        }
        if (text.matches(CONTAINS_WORD_PREFIX_REGEX + CHEAPEST_TERMS + CONTAINS_WORD_SUFFIX_REGEX)) {
            query.cheapest = true;
            text = text.replaceAll(WORD_BOUNDARY_REGEX + CHEAPEST_TERMS + WORD_BOUNDARY_REGEX, SPACE);
        }
        if (text.matches(CONTAINS_WORD_PREFIX_REGEX + UNDERSTATED_TERMS + CONTAINS_WORD_SUFFIX_REGEX)) {
            query.understatedPreference = true;
            text = text.replaceAll(WORD_BOUNDARY_REGEX + UNDERSTATED_TERMS + WORD_BOUNDARY_REGEX, SPACE);
        }
        if (text.matches(CONTAINS_WORD_PREFIX_REGEX + WEDDING + CONTAINS_WORD_SUFFIX_REGEX)) {
            query.weddingPreference = true;
            text = text.replaceAll(WORD_BOUNDARY_REGEX + WEDDING + WORD_BOUNDARY_REGEX, SPACE);
        }
        Matcher excluded = Pattern.compile(EXCLUDED_DECORATION_REGEX).matcher(text);
        if (excluded.find()) {
            query.excludedDecoration = excluded.group(1);
            text = excluded.replaceFirst(SPACE);
        }
        Matcher decoration = Pattern.compile(DECORATION_REGEX).matcher(text);
        if (decoration.find()) {
            query.decoration = decoration.group(1);
            text = decoration.replaceFirst(SPACE);
        }
        for (Category category : CATEGORIES) {
            if (text.matches(CONTAINS_WORD_PREFIX_REGEX + category.pattern() + CONTAINS_WORD_SUFFIX_REGEX)) {
                if (query.category != null) query.unsupported = MULTIPLE_CATEGORIES;
                query.category = category.name();
                text = text.replaceAll(WORD_BOUNDARY_REGEX + category.pattern() + WORD_BOUNDARY_REGEX, SPACE);
            }
        }
        for (String color : COLORS) {
            if (text.matches(CONTAINS_WORD_PREFIX_REGEX + color + CONTAINS_WORD_SUFFIX_REGEX)) {
                if (query.color != null) query.unsupported = MULTIPLE_COLORS;
                query.color = color;
                text = text.replaceAll(WORD_BOUNDARY_REGEX + color + WORD_BOUNDARY_REGEX, SPACE);
            }
        }
        for (String material : MATERIALS) {
            if (text.matches(CONTAINS_WORD_PREFIX_REGEX + material + CONTAINS_WORD_SUFFIX_REGEX)) {
                if (query.material != null) query.unsupported = MULTIPLE_MATERIALS;
                query.material = material;
                text = text.replaceAll(WORD_BOUNDARY_REGEX + material + WORD_BOUNDARY_REGEX, SPACE);
            }
        }
        Matcher sleeve = Pattern.compile(SLEEVE_REGEX).matcher(text);
        if (sleeve.find()) {
            query.sleeve = sleeve.group(2) == null
                    ? SLEEVELESS : sleeve.group(2).replace(SPACE_CHARACTER, SLEEVE_WORD_SEPARATOR);
            text = sleeve.replaceFirst(SPACE);
        }
        Matcher occasion = Pattern.compile(OCCASION_REGEX).matcher(text);
        if (occasion.find()) {
            query.occasion = occasion.group(1);
            text = occasion.replaceFirst(SPACE);
        }
        Matcher fit = Pattern.compile(FIT_REGEX).matcher(text);
        if (fit.find()) {
            query.fit = fit.group(1);
            text = fit.replaceFirst(SPACE);
        }
        Matcher pattern = Pattern.compile(PATTERN_REGEX).matcher(text);
        if (pattern.find()) {
            query.pattern = pattern.group(1);
            text = pattern.replaceFirst(SPACE);
        }
        if (TROUSERS.equals(query.category)) {
            Matcher dimensions = Pattern.compile(DIMENSIONS_REGEX).matcher(text);
            if (dimensions.find()) {
                query.waist = Integer.parseInt(dimensions.group(1));
                query.inseam = Integer.parseInt(dimensions.group(2));
                text = dimensions.replaceFirst(SPACE);
            }
        }
        Matcher waist = Pattern.compile(WAIST_REGEX).matcher(text);
        if (query.waist == null && waist.find()) {
            query.waist = Integer.parseInt(waist.group(1));
            text = waist.replaceFirst(SPACE);
        }
        Matcher inseam = Pattern.compile(INSEAM_REGEX).matcher(text);
        if (query.inseam == null && inseam.find()) {
            query.inseam = Integer.parseInt(inseam.group(1));
            text = inseam.replaceFirst(SPACE);
        }
        Matcher size = Pattern.compile(SIZE_REGEX).matcher(text);
        if (size.find()) {
            query.size = size.group(1).toUpperCase(Locale.ROOT);
            text = size.replaceFirst(SPACE);
        }
        if (TROUSERS.equals(query.category) && query.waist == null) {
            Matcher bareWaist = Pattern.compile(BARE_WAIST_REGEX).matcher(text);
            if (bareWaist.find()) {
                query.waist = Integer.parseInt(bareWaist.group(1));
                text = bareWaist.replaceFirst(SPACE);
            }
        }
        text = text.replaceAll(FILLER_WORDS_REGEX, SPACE);
        text = text.replaceAll(NON_ALPHANUMERIC_REGEX, SPACE).trim();
        if (!text.isEmpty() && query.unsupported == null) query.unsupported = text;
        return query;
    }
}
