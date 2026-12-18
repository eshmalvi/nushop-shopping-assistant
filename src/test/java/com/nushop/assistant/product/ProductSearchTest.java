package com.nushop.assistant.product;

import static com.nushop.assistant.constants.AssistantConstants.ALL_VARIANTS;
import static com.nushop.assistant.constants.AssistantTestConstants.COTTON_KURTA_QUERY;
import static com.nushop.assistant.constants.AssistantTestConstants.FREE_DELIVERY_QUERY;
import static com.nushop.assistant.constants.AssistantTestConstants.LEGACY_KURTA_SKU;
import static com.nushop.assistant.constants.AssistantTestConstants.NAVY_SHIRT_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.AMBIGUOUS_PRODUCT_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CAPPED_TROUSERS_TOTAL;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CATALOG_NAVY_COLOR;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHAIN_FOLLOW_UP_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHEAPEST_FORMAL_TROUSERS_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHEAPEST_FORMAL_TROUSER_SKU;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHEAPEST_TROUSERS_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CHEAPEST_TROUSERS_UNDERSTOOD;
import static com.nushop.assistant.constants.ProductSearchTestConstants.COMPACT_TROUSER_SIZE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CONFLICTING_PRICE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CONFLICTING_WAIST_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.CONTRACTION_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.DRESS_CATEGORY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EMBROIDERED_DECORATION;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EVERYDAY_WORDING_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EXCLUDED_EMBROIDERY_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.EXCLUSIVE_PRICE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.FOLLOW_UP_NOTE;
import static com.nushop.assistant.constants.ProductSearchTestConstants.FORMAL_OCCASION;
import static com.nushop.assistant.constants.ProductSearchTestConstants.GREETING;
import static com.nushop.assistant.constants.ProductSearchTestConstants.HELP_INTENT;
import static com.nushop.assistant.constants.ProductSearchTestConstants.INCLUSIVE_PRICE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.LARGE_SIZE;
import static com.nushop.assistant.constants.ProductSearchTestConstants.LARGE_SIZE_FILTER;
import static com.nushop.assistant.constants.ProductSearchTestConstants.LOW_PRICE_PREFERENCE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.NAVY_FILTER;
import static com.nushop.assistant.constants.ProductSearchTestConstants.NAVY_SHIRT_NO_MATCH_REPLY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.NAVY_WITHOUT_CATEGORY_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.NORMALIZED_OFF_WHITE_COLOR;
import static com.nushop.assistant.constants.ProductSearchTestConstants.OFF_WHITE_KURTA_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.PRICE_FILTER;
import static com.nushop.assistant.constants.ProductSearchTestConstants.PRINTED_DECORATION;
import static com.nushop.assistant.constants.ProductSearchTestConstants.PRINTED_KURTA_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.PRODUCT_REFERENCE_PROMPT;
import static com.nushop.assistant.constants.ProductSearchTestConstants.PRODUCT_SEARCH_INTENT;
import static com.nushop.assistant.constants.ProductSearchTestConstants.REPEATED_SKU;
import static com.nushop.assistant.constants.ProductSearchTestConstants.REQUEST_PROMPT;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SEQUIN_DECORATION;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SEQUIN_DRESS_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SHIRT_WITHOUT_COLOR_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SHIRT_WITHOUT_PRICE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SHIRT_WITHOUT_SIZE_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SLIM_FIT;
import static com.nushop.assistant.constants.ProductSearchTestConstants.SLIM_STRIPED_SHIRTS_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.STRAIGHT_KURTA_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.STRIPED_PATTERN;
import static com.nushop.assistant.constants.ProductSearchTestConstants.UNKNOWN_BUTTON_REQUIREMENT_QUERY;
import static com.nushop.assistant.constants.ProductSearchTestConstants.WHITE_ONLY_UNDERSTOOD;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nushop.assistant.ShoppingAssistant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductSearchTest {
    @Autowired VariantRepository repository;
    @Autowired ProductQueryParser parser;
    @Autowired ProductSearchService search;
    @Autowired ShoppingAssistant assistant;

    @Test
    void importsEveryVariantEvenWhenSkusRepeat() {
        assertEquals(537, repository.count());
        assertEquals(2, repository.findAll().stream().filter(v -> v.sku.equals(REPEATED_SKU)).count());
    }

    @Test
    void allConstraintsMustMatchTheSameInStockVariant() {
        ProductQuery query = parser.parse(NAVY_SHIRT_QUERY);
        assertNull(query.unsupported);
        assertTrue(search.search(query).isEmpty());
    }

    @Test
    void readsMissingOptionsFromTheTitle() {
        ProductQuery query = parser.parse(COTTON_KURTA_QUERY);
        assertNull(query.unsupported);
        assertTrue(search.search(query).stream().anyMatch(v -> v.sku.equals(LEGACY_KURTA_SKU) && v.price == 1349 && v.stock == 6));
    }

    @Test
    void cheapestSortsAfterApplyingWaistAndOccasion() {
        ProductQuery query = parser.parse(CHEAPEST_FORMAL_TROUSERS_QUERY);
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertEquals(CHEAPEST_FORMAL_TROUSER_SKU, variants.get(0).sku);
        assertEquals(1550, variants.get(0).price);
        for (Variant variant : variants) {
            assertEquals(32, variant.waist);
            assertEquals(FORMAL_OCCASION, variant.occasion);
            assertTrue(variant.stock > 0);
        }
    }

    @Test
    void underIsExclusiveAndUpToIsInclusive() {
        List<Variant> under = search.search(parser.parse(EXCLUSIVE_PRICE_QUERY));
        List<Variant> upTo = search.search(parser.parse(INCLUSIVE_PRICE_QUERY));
        assertTrue(under.stream().allMatch(v -> v.price < 1250));
        assertTrue(upTo.stream().anyMatch(v -> v.price == 1250));
    }

    @Test
    void parsesTwoSidedPricesAndCompactTrouserSizesWithoutOverwritingConstraints() {
        ProductQuery query = parser.parse(COMPACT_TROUSER_SIZE_QUERY);
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().anyMatch(v -> v.price == 2400));
        assertTrue(variants.stream().allMatch(v -> v.waist == 32 && v.inseam == 30 && v.price >= 1500 && v.price <= 2400));
        assertNotNull(parser.parse(CONFLICTING_WAIST_QUERY).unsupported);
        assertNotNull(parser.parse(CONFLICTING_PRICE_QUERY).unsupported);
    }

    @Test
    void readsKurtaCutAndPrintFromCatalogEvidence() {
        assertTrue(assistant.answer(STRAIGHT_KURTA_QUERY).contains(LEGACY_KURTA_SKU));
        List<Variant> variants = search.search(parser.parse(PRINTED_KURTA_QUERY));
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().allMatch(v -> PRINTED_DECORATION.equals(v.decoration)));
    }

    @Test
    void sequinIsARequiredConstraint() {
        ProductQuery query = parser.parse(SEQUIN_DRESS_QUERY);
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals(SEQUIN_DECORATION, variant.decoration);
            assertEquals(DRESS_CATEGORY, variant.category);
            assertTrue(variant.price < 3000);
            assertTrue(variant.stock > 0);
        }
    }

    @Test
    void contractionsDoNotCreateSizes() {
        ProductQuery query = parser.parse(CONTRACTION_QUERY);
        assertNull(query.size);
        assertNull(query.unsupported);
        assertFalse(search.search(query).isEmpty());
    }

    @Test
    void readsEverydayWordingWithoutDroppingTheHardFilters() {
        ProductQuery query = parser.parse(EVERYDAY_WORDING_QUERY);
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals(CATALOG_NAVY_COLOR, variant.color);
            assertEquals(LARGE_SIZE, variant.size);
            assertTrue(variant.price < 2000);
        }
        ProductQuery offWhite = parser.parse(OFF_WHITE_KURTA_QUERY);
        assertNull(offWhite.unsupported);
        assertEquals(NORMALIZED_OFF_WHITE_COLOR, offWhite.color);
    }

    @Test
    void treatsFitAndPatternAsHardFilters() {
        ProductQuery query = parser.parse(SLIM_STRIPED_SHIRTS_QUERY);
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals(SLIM_FIT, variant.fit);
            assertEquals(STRIPED_PATTERN, variant.pattern);
        }
    }

    @Test
    void showsParsedIntentAndAsksForMissingProductContext() {
        String parsed = assistant.explain(NAVY_SHIRT_QUERY);
        assertTrue(parsed.contains(PRODUCT_SEARCH_INTENT));
        assertTrue(parsed.contains(NAVY_FILTER));
        assertTrue(parsed.contains(LARGE_SIZE_FILTER));
        assertTrue(parsed.contains(PRICE_FILTER));
        assertEquals(HELP_INTENT, assistant.explain(FREE_DELIVERY_QUERY));
        assertTrue(assistant.answer(AMBIGUOUS_PRODUCT_QUERY).startsWith(PRODUCT_REFERENCE_PROMPT));
    }

    @Test
    void repliesStateWhatWasUnderstoodAndCapTheListWithoutHidingTheTotal() {
        List<String> capped = assistant.answer(CHEAPEST_TROUSERS_QUERY).lines().toList();
        List<String> all = assistant.answer(CHEAPEST_TROUSERS_QUERY, ALL_VARIANTS).lines().toList();

        assertEquals(CHEAPEST_TROUSERS_UNDERSTOOD, capped.get(0));
        assertEquals(7, capped.size());
        assertEquals(all.subList(0, 6), capped.subList(0, 6));
        assertTrue(capped.get(6).startsWith(CAPPED_TROUSERS_TOTAL));
        assertEquals(116, all.size());
    }

    @Test
    void noMatchNamesEachSingleConstraintWhoseRemovalWouldMatch() {
        assertEquals(NAVY_SHIRT_NO_MATCH_REPLY, assistant.answer(NAVY_SHIRT_QUERY));
        assertEquals(21, search.search(parser.parse(SHIRT_WITHOUT_COLOR_QUERY)).size());
        assertEquals(8, search.search(parser.parse(SHIRT_WITHOUT_SIZE_QUERY)).size());
        assertEquals(6, search.search(parser.parse(SHIRT_WITHOUT_PRICE_QUERY)).size());
        assertTrue(search.search(parser.parse(NAVY_WITHOUT_CATEGORY_QUERY)).isEmpty());
    }

    @Test
    void marksFollowUpsBecauseEarlierConstraintsAreNotKept() {
        List<String> reply = assistant.answer(CHAIN_FOLLOW_UP_QUERY).lines().toList();

        assertEquals(WHITE_ONLY_UNDERSTOOD, reply.get(0));
        assertEquals(FOLLOW_UP_NOTE, reply.get(1));
        assertTrue(assistant.explain(CHAIN_FOLLOW_UP_QUERY).endsWith(FOLLOW_UP_NOTE));
        assertFalse(assistant.answer(CHEAPEST_TROUSERS_QUERY).contains(FOLLOW_UP_NOTE));
    }

    @Test
    void greetingsGetAPromptInsteadOfProducts() {
        assertTrue(assistant.answer(GREETING).startsWith(REQUEST_PROMPT));
    }

    @Test
    void expensivePreferenceSortsWithoutInventingAPriceLimit() {
        ProductQuery query = parser.parse(LOW_PRICE_PREFERENCE_QUERY);
        assertNull(query.unsupported);
        assertTrue(query.cheapest);
        assertNull(query.maxPrice);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertTrue(variants.get(0).price <= variants.get(variants.size() - 1).price);
    }

    @Test
    void doesNotIgnoreUnrecognizedOrNegativeRequirements() {
        ProductQuery unknown = parser.parse(UNKNOWN_BUTTON_REQUIREMENT_QUERY);
        assertNotNull(unknown.unsupported);
        assertTrue(search.search(unknown).isEmpty());
        ProductQuery excluded = parser.parse(EXCLUDED_EMBROIDERY_QUERY);
        assertNull(excluded.unsupported);
        List<Variant> variants = search.search(excluded);
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().allMatch(v -> v.decoration != null && !v.decoration.equals(EMBROIDERED_DECORATION)));
    }
}
