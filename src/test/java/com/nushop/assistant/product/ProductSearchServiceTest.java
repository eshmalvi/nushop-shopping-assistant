package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.COTTON_BLEND_MATERIAL;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.COTTON_MATERIAL;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.EMBROIDERED_DECORATION;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.FIRST_PRODUCT_ID;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.FIRST_SKU;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.LARGE_SIZE;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.LINEN_BLEND_MATERIAL;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.LINEN_MATERIAL;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.MEDIUM_SIZE;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.NAVY_COLOR;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.PRICE_LIMIT_FILTER;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.PRINTED_DECORATION;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.SECOND_PRODUCT_ID;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.SECOND_SKU;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.SHIRT_CATEGORY;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.UNKNOWN_REQUIREMENT;
import static com.nushop.assistant.constants.ProductSearchServiceTestConstants.WHITE_COLOR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

class ProductSearchServiceTest {
    private VariantRepository repository;
    private ProductSearchService search;
    private List<Variant> rows;

    @BeforeEach
    void setUp() {
        repository = mock(VariantRepository.class);
        search = new ProductSearchService(repository);
        rows = new ArrayList<>();
        when(repository.findByStockGreaterThan(0)).thenReturn(rows);
    }

    @Test
    void loadsOnceAndDoesNotExposeTheSnapshotList() {
        Variant variant = variant(FIRST_PRODUCT_ID, FIRST_SKU, 1250);
        rows.add(variant);
        loadSnapshot();
        rows.clear();

        List<Variant> first = search.search(new ProductQuery());
        assertEquals(List.of(variant), first);
        first.clear();
        assertEquals(List.of(variant), search.search(new ProductQuery()));
        verify(repository).findByStockGreaterThan(0);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void anEmptyCatalogStaysEmptyWithoutRefetching() {
        loadSnapshot();
        assertTrue(search.search(new ProductQuery()).isEmpty());
        assertTrue(search.search(new ProductQuery()).isEmpty());
        verify(repository).findByStockGreaterThan(0);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void failedSnapshotLoadingFailsStartupInsteadOfReportingNoMatches() {
        when(repository.findByStockGreaterThan(0)).thenThrow(new IllegalStateException());
        assertThrows(IllegalStateException.class, this::loadSnapshot);
    }

    @Test
    void rejectsUnsupportedQueriesWithoutRefetching() {
        rows.add(variant(FIRST_PRODUCT_ID, FIRST_SKU, 1250));
        loadSnapshot();
        ProductQuery query = new ProductQuery();
        query.unsupported = UNKNOWN_REQUIREMENT;

        assertTrue(search.search(query).isEmpty());
        verify(repository).findByStockGreaterThan(0);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void doesNotCombineColorSizeOrPriceAcrossVariants() {
        rows.add(variant(FIRST_PRODUCT_ID, FIRST_SKU, 1799));
        Variant white = variant(FIRST_PRODUCT_ID, SECOND_SKU, 999);
        white.color = WHITE_COLOR;
        white.size = MEDIUM_SIZE;
        rows.add(white);
        loadSnapshot();
        ProductQuery query = new ProductQuery();
        query.color = NAVY_COLOR;
        query.size = LARGE_SIZE;
        query.maxPrice = 1500;

        assertTrue(search.search(query).isEmpty());
    }

    @Test
    void countsWhatDroppingEachSingleFilterWouldMatch() {
        rows.add(variant(FIRST_PRODUCT_ID, FIRST_SKU, 1799));
        Variant white = variant(FIRST_PRODUCT_ID, SECOND_SKU, 999);
        white.color = WHITE_COLOR;
        white.size = MEDIUM_SIZE;
        rows.add(white);
        loadSnapshot();
        ProductQuery query = new ProductQuery();
        query.color = NAVY_COLOR;
        query.size = LARGE_SIZE;
        query.maxPrice = 1500;

        assertEquals(Map.of(PRICE_LIMIT_FILTER, 1), search.matchCountsWithoutOneFilter(query));
        assertEquals(1500, query.maxPrice);
        query.color = null;
        query.size = null;
        query.maxPrice = 900;
        assertTrue(search.search(query).isEmpty());
        assertTrue(search.matchCountsWithoutOneFilter(query).isEmpty());
    }

    @Test
    void preservesBothPriceBoundariesAndStableTieBreaks() {
        Variant second = variant(SECOND_PRODUCT_ID, FIRST_SKU, 1250);
        Variant first = variant(FIRST_PRODUCT_ID, FIRST_SKU, 1250);
        rows.addAll(List.of(second, first));
        loadSnapshot();
        ProductQuery query = new ProductQuery();
        query.cheapest = true;
        query.minPrice = 1250;
        query.maxPrice = 1250;

        assertTrue(search.search(query).isEmpty());
        query.minInclusive = true;
        assertTrue(search.search(query).isEmpty());
        query.maxInclusive = true;
        assertEquals(List.of(first, second), search.search(query));
        query.minInclusive = false;
        assertTrue(search.search(query).isEmpty());
    }

    @Test
    void preservesMaterialBlendsAndUnknownDecorationRules() {
        Variant cotton = variant(FIRST_PRODUCT_ID, FIRST_SKU, 1250);
        Variant linen = variant(SECOND_PRODUCT_ID, SECOND_SKU, 1250);
        linen.material = LINEN_BLEND_MATERIAL;
        linen.decoration = PRINTED_DECORATION;
        rows.addAll(List.of(cotton, linen));
        loadSnapshot();
        ProductQuery query = new ProductQuery();
        query.material = COTTON_MATERIAL;
        assertEquals(List.of(cotton), search.search(query));
        query.material = LINEN_MATERIAL;
        assertEquals(List.of(linen), search.search(query));
        query.material = null;
        query.excludedDecoration = EMBROIDERED_DECORATION;
        assertEquals(List.of(linen), search.search(query));
    }

    private void loadSnapshot() {
        search.run(new DefaultApplicationArguments());
    }

    private Variant variant(String productId, String sku, int price) {
        Variant variant = new Variant();
        variant.productId = productId;
        variant.sku = sku;
        variant.category = SHIRT_CATEGORY;
        variant.color = NAVY_COLOR;
        variant.size = LARGE_SIZE;
        variant.material = COTTON_BLEND_MATERIAL;
        variant.price = price;
        variant.stock = 6;
        return variant;
    }
}
