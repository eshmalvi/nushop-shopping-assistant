package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductQueryParserTestConstants.*;
import static com.nushop.assistant.constants.ProductSearchTestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ProductQueryParserTest {
    private final ProductQueryParser parser = new ProductQueryParser();

    @Test
    void extractsPriceSizeColorAndRankingFromOneMessage() {
        ProductQuery query = parser.parse(COMBINED_FILTERS_QUERY);

        assertNull(query.unsupported);
        assertEquals(TROUSER_CATEGORY, query.category);
        assertEquals(NORMALIZED_OFF_WHITE_COLOR, query.color);
        assertEquals(32, query.waist);
        assertEquals(30, query.inseam);
        assertEquals(1500, query.minPrice);
        assertEquals(2400, query.maxPrice);
        assertTrue(query.minInclusive);
        assertTrue(query.maxInclusive);
        assertTrue(query.cheapest);
    }

    @Test
    void treatsNegatedDecorationAsAnExclusionNotARequirement() {
        ProductQuery query = parser.parse(EXCLUDED_EMBROIDERY_QUERY);

        assertNull(query.unsupported);
        assertNull(query.decoration);
        assertEquals(EMBROIDERED_DECORATION, query.excludedDecoration);
    }

    @Test
    void infersWaistFromANumberOnlyForTrousers() {
        ProductQuery trousers = parser.parse(CHEAPEST_FORMAL_TROUSERS_QUERY);
        ProductQuery shirt = parser.parse(SHIRT_WITH_NUMERIC_SIZE_QUERY);

        assertEquals(32, trousers.waist);
        assertNull(trousers.unsupported);
        assertNull(shirt.waist);
        assertEquals(UNRECOGNIZED_NUMERIC_SIZE, shirt.unsupported);
    }

    @Test
    void flagsASecondPriceLimitInsteadOfOverwritingTheRange() {
        ProductQuery query = parser.parse(CONFLICTING_PRICE_QUERY);

        assertEquals(1500, query.minPrice);
        assertEquals(2400, query.maxPrice);
        assertEquals(UNRECOGNIZED_PRICE_LIMIT, query.unsupported);
    }

    @Test
    void flagsASecondWaistInsteadOfOverwritingTheDimensions() {
        ProductQuery query = parser.parse(CONFLICTING_WAIST_QUERY);

        assertEquals(32, query.waist);
        assertEquals(30, query.inseam);
        assertEquals(UNRECOGNIZED_WAIST, query.unsupported);
    }

    @Test
    void reportsUnrecognizedWordsAfterRemovingKnownFiltersAndFiller() {
        ProductQuery query = parser.parse(UNKNOWN_BUTTON_REQUIREMENT_QUERY);

        assertEquals(UNRECOGNIZED_BUTTON_REQUIREMENT, query.unsupported);
    }
}
