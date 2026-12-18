package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.ATTRIBUTE_FILTER_FORMAT;
import static com.nushop.assistant.constants.ProductConstants.AT_LEAST_OPERATOR;
import static com.nushop.assistant.constants.ProductConstants.AT_MOST_OPERATOR;
import static com.nushop.assistant.constants.ProductConstants.CATEGORY;
import static com.nushop.assistant.constants.ProductConstants.COLOR;
import static com.nushop.assistant.constants.ProductConstants.DECORATION;
import static com.nushop.assistant.constants.ProductConstants.EXCLUDED_DECORATION;
import static com.nushop.assistant.constants.ProductConstants.FIT;
import static com.nushop.assistant.constants.ProductConstants.GREATER_THAN;
import static com.nushop.assistant.constants.ProductConstants.INSEAM;
import static com.nushop.assistant.constants.ProductConstants.LESS_THAN;
import static com.nushop.assistant.constants.ProductConstants.LOWER_PRICE_FIRST;
import static com.nushop.assistant.constants.ProductConstants.MATERIAL;
import static com.nushop.assistant.constants.ProductConstants.NOT_TOO_FLASHY;
import static com.nushop.assistant.constants.ProductConstants.OCCASION;
import static com.nushop.assistant.constants.ProductConstants.PATTERN;
import static com.nushop.assistant.constants.ProductConstants.PRICE_FILTER_FORMAT;
import static com.nushop.assistant.constants.ProductConstants.SIZE;
import static com.nushop.assistant.constants.ProductConstants.SLEEVE;
import static com.nushop.assistant.constants.ProductConstants.WAIST;
import static com.nushop.assistant.constants.ProductConstants.WEDDING_OR_FESTIVE;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

public class ProductQuery {
    String category;
    String color;
    String size;
    String material;
    String occasion;
    String sleeve;
    String fit;
    String pattern;
    String decoration;
    String excludedDecoration;
    Integer waist;
    Integer inseam;
    Integer maxPrice;
    Integer minPrice;
    boolean maxInclusive;
    boolean minInclusive;
    boolean cheapest;
    boolean weddingPreference;
    boolean understatedPreference;
    @Getter
    String unsupported;

    public List<String> getFilters() {
        List<String> filters = new ArrayList<>();
        add(filters, CATEGORY, category);
        add(filters, COLOR, color);
        add(filters, SIZE, size);
        add(filters, MATERIAL, material);
        add(filters, OCCASION, occasion);
        add(filters, SLEEVE, sleeve);
        add(filters, FIT, fit);
        add(filters, PATTERN, pattern);
        add(filters, DECORATION, decoration);
        add(filters, EXCLUDED_DECORATION, excludedDecoration);
        add(filters, WAIST, waist);
        add(filters, INSEAM, inseam);
        if (maxPrice != null) filters.add(PRICE_FILTER_FORMAT.formatted(maxInclusive ? AT_MOST_OPERATOR : LESS_THAN, maxPrice));
        if (minPrice != null) filters.add(PRICE_FILTER_FORMAT.formatted(minInclusive ? AT_LEAST_OPERATOR : GREATER_THAN, minPrice));
        return filters;
    }

    public List<String> getPreferences() {
        List<String> preferences = new ArrayList<>();
        if (cheapest) preferences.add(LOWER_PRICE_FIRST);
        if (weddingPreference) preferences.add(WEDDING_OR_FESTIVE);
        if (understatedPreference) preferences.add(NOT_TOO_FLASHY);
        return preferences;
    }

    private void add(List<String> filters, String name, Object value) {
        if (value != null) filters.add(ATTRIBUTE_FILTER_FORMAT.formatted(name, value));
    }
}
