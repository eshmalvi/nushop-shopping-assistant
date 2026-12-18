package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.BEADED;
import static com.nushop.assistant.constants.ProductConstants.COTTON;
import static com.nushop.assistant.constants.ProductConstants.COTTON_WORD_PATTERN;
import static com.nushop.assistant.constants.ProductConstants.FESTIVE;
import static com.nushop.assistant.constants.ProductConstants.LINEN;
import static com.nushop.assistant.constants.ProductConstants.LINEN_WORD_PATTERN;
import static com.nushop.assistant.constants.ProductConstants.SEQUIN;
import static com.nushop.assistant.constants.ProductConstants.WEDDING;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Order(2)
public class ProductSearchService implements ApplicationRunner {
    private final VariantRepository repository;
    private List<Variant> inStockVariants = List.of();

    @Override
    public void run(ApplicationArguments args) {
        inStockVariants = List.copyOf(repository.findByStockGreaterThan(0));
    }

    public List<Variant> search(ProductQuery query) {
        List<Variant> matches = new ArrayList<>();
        if (query.unsupported != null) return matches;
        for (Variant variant : inStockVariants) {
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
        return matchesIfPresent(query.category, variant.category)
                && matchesIfPresent(query.color, variant.color)
                && matchesIfPresent(query.size, variant.size)
                && (query.material == null || hasMaterial(variant.material, query.material))
                && matchesIfPresent(query.occasion, variant.occasion)
                && matchesIfPresent(query.sleeve, variant.sleeve)
                && matchesIfPresent(query.fit, variant.fit)
                && matchesIfPresent(query.pattern, variant.pattern)
                && (query.waist == null || query.waist.equals(variant.waist))
                && (query.inseam == null || query.inseam.equals(variant.inseam))
                && (query.maxPrice == null || variant.price < query.maxPrice
                        || (query.maxInclusive && variant.price == query.maxPrice))
                && (query.minPrice == null || variant.price > query.minPrice
                        || (query.minInclusive && variant.price == query.minPrice))
                && matchesIfPresent(query.decoration, variant.decoration)
                && (query.excludedDecoration == null || (variant.decoration != null
                        && !same(query.excludedDecoration, variant.decoration)));
    }

    private boolean matchesIfPresent(String expected, String actual) {
        return expected == null || same(expected, actual);
    }

    private boolean same(String expected, String actual) {
        return actual != null && expected.equalsIgnoreCase(actual);
    }

    private boolean hasMaterial(String actual, String expected) {
        return actual != null && (actual.equalsIgnoreCase(expected)
                || (expected.equals(COTTON) && COTTON_WORD_PATTERN.matcher(actual.toLowerCase()).matches())
                || (expected.equals(LINEN) && LINEN_WORD_PATTERN.matcher(actual.toLowerCase()).matches()));
    }

    private int preferenceScore(Variant variant, ProductQuery query) {
        int score = 0;
        if (query.weddingPreference && !same(WEDDING, variant.occasion) && !same(FESTIVE, variant.occasion)) score++;
        if (query.understatedPreference && (same(SEQUIN, variant.decoration) || same(BEADED, variant.decoration))) score++;
        return score;
    }
}
