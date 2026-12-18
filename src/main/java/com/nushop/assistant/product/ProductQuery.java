package com.nushop.assistant.product;

import java.util.ArrayList;
import java.util.List;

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
    String unsupported;

    public List<String> getFilters() {
        List<String> filters = new ArrayList<>();
        add(filters, "category", category);
        add(filters, "color", color);
        add(filters, "size", size);
        add(filters, "material", material);
        add(filters, "occasion", occasion);
        add(filters, "sleeve", sleeve);
        add(filters, "fit", fit);
        add(filters, "pattern", pattern);
        add(filters, "decoration", decoration);
        add(filters, "exclude decoration", excludedDecoration);
        add(filters, "waist", waist);
        add(filters, "inseam", inseam);
        if (maxPrice != null) filters.add("price " + (maxInclusive ? "<= " : "< ") + maxPrice);
        if (minPrice != null) filters.add("price " + (minInclusive ? ">= " : "> ") + minPrice);
        return filters;
    }

    public List<String> getPreferences() {
        List<String> preferences = new ArrayList<>();
        if (cheapest) preferences.add("lower price first");
        if (weddingPreference) preferences.add("wedding or festive");
        if (understatedPreference) preferences.add("not too flashy");
        return preferences;
    }

    public String getUnsupported() {
        return unsupported;
    }

    private void add(List<String> filters, String name, Object value) {
        if (value != null) filters.add(name + "=" + value);
    }
}
