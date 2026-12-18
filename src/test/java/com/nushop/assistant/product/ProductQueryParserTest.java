package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductQueryParserTestConstants.COMBINED_FILTERS_QUERY;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.SHIRT_WITH_NUMERIC_SIZE_QUERY;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.TROUSER_CATEGORY;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.UNRECOGNIZED_BUTTON_REQUIREMENT;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.UNRECOGNIZED_NUMERIC_SIZE;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.UNRECOGNIZED_PRICE_LIMIT;
import static com.nushop.assistant.constants.ProductQueryParserTestConstants.UNRECOGNIZED_WAIST;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHEAPEST_FORMAL_TROUSERS_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CONFLICTING_PRICE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CONFLICTING_WAIST_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EMBROIDERED_DECORATION;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EXCLUDED_EMBROIDERY_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.NORMALIZED_OFF_WHITE_COLOR;
import static com.nushop.assistant.constants.ProductSearchTestConstants.UNKNOWN_BUTTON_REQUIREMENT_QUERY;
import static com.nushop.assistant.constants.ProductConstants.COLORS;
import static com.nushop.assistant.constants.ProductConstants.MATERIALS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProductQueryParserTest {
    private final ProductQueryParser parser = new ProductQueryParser();

    @Test
    void compiledVocabularyKeepsLongestFirstColorAndMaterialMatches() {
        for (String color : COLORS) {
            ProductQuery query = parser.parse(color);
            assertNull(query.unsupported);
            assertEquals(color, query.color);
        }
        for (String material : MATERIALS) {
            ProductQuery query = parser.parse(material);
            assertNull(query.unsupported);
            assertEquals(material, query.material);
        }
    }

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
