package com.nushop.assistant.evaluation;

import static com.nushop.assistant.constants.CatalogOracleConstants.ATTRIBUTES;
import static com.nushop.assistant.constants.CatalogOracleConstants.CATALOG_PATH;
import static com.nushop.assistant.constants.CatalogOracleConstants.CATEGORY_PATH;
import static com.nushop.assistant.constants.CatalogOracleConstants.COLOR;
import static com.nushop.assistant.constants.CatalogOracleConstants.COTTON;
import static com.nushop.assistant.constants.CatalogOracleConstants.DUPLICATE_ROW_FORMAT;
import static com.nushop.assistant.constants.CatalogOracleConstants.INSEAM;
import static com.nushop.assistant.constants.CatalogOracleConstants.LEGACY_COTTON_REGEX;
import static com.nushop.assistant.constants.CatalogOracleConstants.LEGACY_TITLE;
import static com.nushop.assistant.constants.CatalogOracleConstants.LEGACY_WAIST_PREFIX;
import static com.nushop.assistant.constants.CatalogOracleConstants.MATERIAL;
import static com.nushop.assistant.constants.CatalogOracleConstants.OCCASION;
import static com.nushop.assistant.constants.CatalogOracleConstants.OPTIONS;
import static com.nushop.assistant.constants.CatalogOracleConstants.PRICE;
import static com.nushop.assistant.constants.CatalogOracleConstants.PRODUCT_ID;
import static com.nushop.assistant.constants.CatalogOracleConstants.ROW_KEY_SEPARATOR;
import static com.nushop.assistant.constants.CatalogOracleConstants.SIZE;
import static com.nushop.assistant.constants.CatalogOracleConstants.SKU;
import static com.nushop.assistant.constants.CatalogOracleConstants.STOCK;
import static com.nushop.assistant.constants.CatalogOracleConstants.TITLE;
import static com.nushop.assistant.constants.CatalogOracleConstants.TITLE_CATEGORIES;
import static com.nushop.assistant.constants.CatalogOracleConstants.VARIANTS;
import static com.nushop.assistant.constants.CatalogOracleConstants.WAIST;
import static com.nushop.assistant.constants.CatalogOracleConstants.WORK;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.SPACE_CHARACTER;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.MatchResult;
import lombok.Builder;

final class CatalogOracle {
    static Map<String, Row> read(ObjectMapper json) throws IOException {
        Map<String, Row> rows = new LinkedHashMap<>();
        try (var input = CatalogOracle.class.getResourceAsStream(CATALOG_PATH)) {
            for (JsonNode product : json.readTree(input)) {
                String title = lower(product.path(TITLE).asText());
                var titleMatcher = LEGACY_TITLE.matcher(title);
                MatchResult titleOptions = titleMatcher.matches() ? titleMatcher.toMatchResult() : null;
                String category = category(product, titleOptions != null ? titleOptions.group(1) : title);
                JsonNode attributes = product.path(ATTRIBUTES);
                String productId = product.path(PRODUCT_ID).asText();
                for (JsonNode variant : product.path(VARIANTS)) {
                    String key = productId + ROW_KEY_SEPARATOR + variant.path(SKU).asText();
                    Row row = readRow(variant, attributes, category, titleOptions);
                    if (rows.putIfAbsent(key, row) != null) {
                        throw new IllegalStateException(DUPLICATE_ROW_FORMAT.formatted(key));
                    }
                }
            }
        }
        return rows;
    }

    private static Row readRow(JsonNode variant, JsonNode attributes, String category, MatchResult titleOptions) {
        JsonNode options = variant.path(OPTIONS);
        String titleColor = titleOptions != null ? titleOptions.group(2) : EMPTY_TEXT;
        String suffix = titleOptions != null ? titleOptions.group(3) : EMPTY_TEXT;
        boolean hasWaistSuffix = suffix.startsWith(LEGACY_WAIST_PREFIX);
        String material = lower(attributes.path(MATERIAL).asText(EMPTY_TEXT));
        if (material.isEmpty() && titleOptions != null && titleOptions.group(1).matches(LEGACY_COTTON_REGEX)) {
            material = COTTON;
        }

        return Row.builder()
                .category(category)
                .color(lower(options.path(COLOR).asText(titleColor)))
                .size(lower(options.path(SIZE).asText(hasWaistSuffix ? EMPTY_TEXT : suffix)))
                .waist(options.path(WAIST).asText(hasWaistSuffix ? suffix.substring(LEGACY_WAIST_PREFIX.length()) : EMPTY_TEXT))
                .inseam(options.path(INSEAM).asText(EMPTY_TEXT))
                .occasion(attributes.path(OCCASION).asText(EMPTY_TEXT))
                .material(material)
                .work(attributes.path(WORK).asText(EMPTY_TEXT))
                .price(variant.required(PRICE).intValue())
                .stock(variant.required(STOCK).intValue())
                .build();
    }

    private static String category(JsonNode product, String title) {
        for (JsonNode segment : product.path(CATEGORY_PATH)) {
            String category = lower(segment.asText(EMPTY_TEXT));
            if (TITLE_CATEGORIES.containsValue(category)) return category;
        }
        String lastWord = title.substring(title.lastIndexOf(SPACE_CHARACTER) + 1);
        return TITLE_CATEGORIES.getOrDefault(lastWord, EMPTY_TEXT);
    }

    private static String lower(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    @Builder
    record Row(String category, String color, String size, String waist, String inseam, String occasion,
            String material, String work, int price, int stock) {
    }
}
