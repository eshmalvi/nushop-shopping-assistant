package com.nushop.assistant.product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductSearchService {
    private final VariantRepository repository;

    public ProductSearchService(VariantRepository repository) {
        this.repository = repository;
    }

    public List<Variant> search(ProductQuery query) {
        List<Variant> matches = new ArrayList<>();
        if (query.unsupported != null) return matches;
        for (Variant variant : repository.findByStockGreaterThan(0)) {
            if (matches(variant, query)) matches.add(variant);
        }
        Comparator<Variant> order = Comparator.comparing((Variant variant) -> variant.sku).thenComparing(variant -> variant.productId);
        if (query.cheapest) order = Comparator.comparingInt((Variant variant) -> variant.price).thenComparing(order);
        if (query.weddingPreference || query.understatedPreference) {
            order = Comparator.comparingInt((Variant variant) -> preferenceScore(variant, query)).thenComparing(order);
        }
        matches.sort(order);
        return matches;
    }

    private boolean matches(Variant variant, ProductQuery query) {
        if (query.category != null && !same(query.category, variant.category)) return false;
        if (query.color != null && !same(query.color, variant.color)) return false;
        if (query.size != null && !same(query.size, variant.size)) return false;
        if (query.material != null && !hasMaterial(variant.material, query.material)) return false;
        if (query.occasion != null && !same(query.occasion, variant.occasion)) return false;
        if (query.sleeve != null && !same(query.sleeve, variant.sleeve)) return false;
        if (query.fit != null && !same(query.fit, variant.fit)) return false;
        if (query.pattern != null && !same(query.pattern, variant.pattern)) return false;
        if (query.waist != null && !query.waist.equals(variant.waist)) return false;
        if (query.inseam != null && !query.inseam.equals(variant.inseam)) return false;
        if (query.maxPrice != null && (variant.price > query.maxPrice
                || (!query.maxInclusive && variant.price == query.maxPrice))) return false;
        if (query.minPrice != null && (variant.price < query.minPrice
                || (!query.minInclusive && variant.price == query.minPrice))) return false;
        if (query.decoration != null && !same(query.decoration, variant.decoration)) return false;
        if (query.excludedDecoration != null && (variant.decoration == null
                || same(query.excludedDecoration, variant.decoration))) return false;
        return true;
    }

    private boolean same(String expected, String actual) {
        return actual != null && expected.equalsIgnoreCase(actual);
    }

    private boolean hasMaterial(String actual, String expected) {
        return actual != null && (actual.equalsIgnoreCase(expected)
                || (expected.equals("cotton") && actual.toLowerCase().matches(".*\\bcotton\\b.*"))
                || (expected.equals("linen") && actual.toLowerCase().matches(".*\\blinen\\b.*")));
    }

    private int preferenceScore(Variant variant, ProductQuery query) {
        int score = 0;
        if (query.weddingPreference && !same("wedding", variant.occasion) && !same("festive", variant.occasion)) score++;
        if (query.understatedPreference && (same("sequin", variant.decoration) || same("beaded", variant.decoration))) score++;
        return score;
    }
}
