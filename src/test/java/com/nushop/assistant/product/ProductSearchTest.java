package com.nushop.assistant.product;

import static org.junit.jupiter.api.Assertions.*;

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
        assertEquals(2, repository.findAll().stream().filter(v -> v.sku.equals("LC-DR-RUS-S-157")).count());
    }

    @Test
    void allConstraintsMustMatchTheSameInStockVariant() {
        ProductQuery query = parser.parse("navy shirt in L under 1500");
        assertNull(query.unsupported);
        assertTrue(search.search(query).isEmpty());
    }

    @Test
    void readsMissingOptionsFromTheTitle() {
        ProductQuery query = parser.parse("cotton kurta size L");
        assertNull(query.unsupported);
        assertTrue(search.search(query).stream().anyMatch(v -> v.sku.equals("GEN-7714") && v.price == 1349 && v.stock == 6));
    }

    @Test
    void cheapestSortsAfterApplyingWaistAndOccasion() {
        ProductQuery query = parser.parse("cheapest formal trousers in 32");
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertEquals("NE-TR-BEI-32-32-849", variants.get(0).sku);
        assertEquals(1550, variants.get(0).price);
        for (Variant variant : variants) {
            assertEquals(32, variant.waist);
            assertEquals("formal", variant.occasion);
            assertTrue(variant.stock > 0);
        }
    }

    @Test
    void underIsExclusiveAndUpToIsInclusive() {
        List<Variant> under = search.search(parser.parse("shirt under 1250"));
        List<Variant> upTo = search.search(parser.parse("shirt up to 1250"));
        assertTrue(under.stream().allMatch(v -> v.price < 1250));
        assertTrue(upTo.stream().anyMatch(v -> v.price == 1250));
    }

    @Test
    void parsesTwoSidedPricesAndCompactTrouserSizesWithoutOverwritingConstraints() {
        ProductQuery query = parser.parse("trousers size 32x30 between 1500 and 2400");
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().anyMatch(v -> v.price == 2400));
        assertTrue(variants.stream().allMatch(v -> v.waist == 32 && v.inseam == 30 && v.price >= 1500 && v.price <= 2400));
        assertNotNull(parser.parse("trousers size 32x30 waist 34").unsupported);
        assertNotNull(parser.parse("trousers between 1500 and 2400 under 2000").unsupported);
    }

    @Test
    void readsKurtaCutAndPrintFromCatalogEvidence() {
        assertTrue(assistant.answer("straight cotton kurta size L").contains("GEN-7714"));
        List<Variant> variants = search.search(parser.parse("printed kurta"));
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().allMatch(v -> "printed".equals(v.decoration)));
    }

    @Test
    void sequinIsARequiredConstraint() {
        ProductQuery query = parser.parse("sequin dress under 3000");
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals("sequin", variant.decoration);
            assertEquals("dresses", variant.category);
            assertTrue(variant.price < 3000);
            assertTrue(variant.stock > 0);
        }
    }

    @Test
    void contractionsDoNotCreateSizes() {
        ProductQuery query = parser.parse("I'm looking for a navy shirt");
        assertNull(query.size);
        assertNull(query.unsupported);
        assertFalse(search.search(query).isEmpty());
    }

    @Test
    void readsEverydayWordingWithoutDroppingTheHardFilters() {
        ProductQuery query = parser.parse("I want to order a navy blue shirt in L below ₹2,000");
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals("Navy", variant.color);
            assertEquals("L", variant.size);
            assertTrue(variant.price < 2000);
        }
        ProductQuery offWhite = parser.parse("I'm looking for an off-white kurta size L");
        assertNull(offWhite.unsupported);
        assertEquals("off white", offWhite.color);
    }

    @Test
    void treatsFitAndPatternAsHardFilters() {
        ProductQuery query = parser.parse("slim-fit striped shirts");
        assertNull(query.unsupported);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        for (Variant variant : variants) {
            assertEquals("slim", variant.fit);
            assertEquals("striped", variant.pattern);
        }
    }

    @Test
    void showsParsedIntentAndAsksForMissingProductContext() {
        String parsed = assistant.explain("navy shirt in L under 1500");
        assertTrue(parsed.contains("Intent: product search"));
        assertTrue(parsed.contains("color=navy"));
        assertTrue(parsed.contains("size=L"));
        assertTrue(parsed.contains("price < 1500"));
        assertEquals("Intent: help", assistant.explain("is delivery free"));
        assertTrue(assistant.answer("is this available in XL").startsWith("Which product"));
    }

    @Test
    void expensivePreferenceSortsWithoutInventingAPriceLimit() {
        ProductQuery query = parser.parse("white shirt but not the expensive ones");
        assertNull(query.unsupported);
        assertTrue(query.cheapest);
        assertNull(query.maxPrice);
        List<Variant> variants = search.search(query);
        assertFalse(variants.isEmpty());
        assertTrue(variants.get(0).price <= variants.get(variants.size() - 1).price);
    }

    @Test
    void doesNotIgnoreUnrecognizedOrNegativeRequirements() {
        ProductQuery unknown = parser.parse("blue shirt with gold buttons");
        assertNotNull(unknown.unsupported);
        assertTrue(search.search(unknown).isEmpty());
        ProductQuery excluded = parser.parse("kurta but not embroidered");
        assertNull(excluded.unsupported);
        List<Variant> variants = search.search(excluded);
        assertFalse(variants.isEmpty());
        assertTrue(variants.stream().allMatch(v -> v.decoration != null && !v.decoration.equals("embroidered")));
    }
}
