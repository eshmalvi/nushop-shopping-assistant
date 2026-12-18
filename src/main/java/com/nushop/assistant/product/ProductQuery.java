package com.nushop.assistant.product;

import static com.nushop.assistant.product.ProductConstants.*;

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
        if (maxPrice != null) filters.add("price " + (maxInclusive ? "<= " : "< ") + maxPrice);
        if (minPrice != null) filters.add("price " + (minInclusive ? ">= " : "> ") + minPrice);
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
        if (value != null) filters.add(name + "=" + value);
    }
}
