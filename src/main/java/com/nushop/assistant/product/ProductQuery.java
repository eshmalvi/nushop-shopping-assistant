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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.With;

@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@With(AccessLevel.PRIVATE)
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
        return filters().stream().map(Filter::label).toList();
    }

    Map<String, ProductQuery> withoutOneFilter() {
        Map<String, ProductQuery> relaxed = new LinkedHashMap<>();
        for (Filter filter : filters()) relaxed.put(filter.label(), filter.without().get());
        return relaxed;
    }

    private List<Filter> filters() {
        List<Filter> filters = new ArrayList<>();
        add(filters, CATEGORY, category, () -> withCategory(null));
        add(filters, COLOR, color, () -> withColor(null));
        add(filters, SIZE, size, () -> withSize(null));
        add(filters, MATERIAL, material, () -> withMaterial(null));
        add(filters, OCCASION, occasion, () -> withOccasion(null));
        add(filters, SLEEVE, sleeve, () -> withSleeve(null));
        add(filters, FIT, fit, () -> withFit(null));
        add(filters, PATTERN, pattern, () -> withPattern(null));
        add(filters, DECORATION, decoration, () -> withDecoration(null));
        add(filters, EXCLUDED_DECORATION, excludedDecoration, () -> withExcludedDecoration(null));
        add(filters, WAIST, waist, () -> withWaist(null));
        add(filters, INSEAM, inseam, () -> withInseam(null));
        if (maxPrice != null) {
            filters.add(new Filter(PRICE_FILTER_FORMAT.formatted(maxInclusive ? AT_MOST_OPERATOR : LESS_THAN, maxPrice),
                    () -> withMaxPrice(null)));
        }
        if (minPrice != null) {
            filters.add(new Filter(PRICE_FILTER_FORMAT.formatted(minInclusive ? AT_LEAST_OPERATOR : GREATER_THAN, minPrice),
                    () -> withMinPrice(null)));
        }
        return filters;
    }

    public List<String> getPreferences() {
        List<String> preferences = new ArrayList<>();
        if (cheapest) preferences.add(LOWER_PRICE_FIRST);
        if (weddingPreference) preferences.add(WEDDING_OR_FESTIVE);
        if (understatedPreference) preferences.add(NOT_TOO_FLASHY);
        return preferences;
    }

    private void add(List<Filter> filters, String name, Object value, Supplier<ProductQuery> without) {
        if (value != null) filters.add(new Filter(ATTRIBUTE_FILTER_FORMAT.formatted(name, value), without));
    }

    private record Filter(String label, Supplier<ProductQuery> without) {
    }
}
