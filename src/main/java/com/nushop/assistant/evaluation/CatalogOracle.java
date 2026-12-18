package com.nushop.assistant.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import lombok.Builder;

final class CatalogOracle {
    private static final Pattern LEGACY_TITLE = Pattern.compile("(?i)(.+) - (.+) - (XS|S|M|L|XL|XXL|W[0-9]+)");
    private static final Map<String, String> TITLE_CATEGORIES = Map.of(
            "shirt", "shirts", "kurta", "kurtas", "dress", "dresses", "trousers", "trousers");

    static Map<String, Row> read(ObjectMapper json) throws IOException {
        Map<String, Row> rows = new LinkedHashMap<>();
        try (var input = CatalogOracle.class.getResourceAsStream("/data/catalog.json")) {
            for (JsonNode product : json.readTree(input)) {
                String title = lower(product.path("title").asText());
                var titleMatcher = LEGACY_TITLE.matcher(title);
                MatchResult titleOptions = titleMatcher.matches() ? titleMatcher.toMatchResult() : null;
                String category = category(product, titleOptions != null ? titleOptions.group(1) : title);
                JsonNode attributes = product.path("attributes");
                String productId = product.path("product_id").asText();
                for (JsonNode variant : product.path("variants")) {
                    String key = productId + "|" + variant.path("sku").asText();
                    Row row = readRow(variant, attributes, category, titleOptions);
                    if (rows.putIfAbsent(key, row) != null) {
                        throw new IllegalStateException("Duplicate catalog row: " + key);
                    }
                }
            }
        }
        return rows;
    }

    private static Row readRow(JsonNode variant, JsonNode attributes, String category, MatchResult titleOptions) {
        JsonNode options = variant.path("options");
        String titleColor = titleOptions != null ? titleOptions.group(2) : "";
        String suffix = titleOptions != null ? titleOptions.group(3) : "";
        boolean hasWaistSuffix = suffix.startsWith("w");
        String material = lower(attributes.path("material").asText(""));
        if (material.isEmpty() && titleOptions != null && titleOptions.group(1).matches(".*\\bcotton\\b.*")) {
            material = "cotton";
        }

        return Row.builder()
                .category(category)
                .color(lower(options.path("color").asText(titleColor)))
                .size(lower(options.path("size").asText(hasWaistSuffix ? "" : suffix)))
                .waist(options.path("waist").asText(hasWaistSuffix ? suffix.substring(1) : ""))
                .inseam(options.path("inseam").asText(""))
                .occasion(attributes.path("occasion").asText(""))
                .material(material)
                .work(attributes.path("work").asText(""))
                .price(variant.required("price").intValue())
                .stock(variant.required("stock").intValue())
                .build();
    }

    private static String category(JsonNode product, String title) {
        for (JsonNode segment : product.path("category_path")) {
            String category = lower(segment.asText(""));
            if (TITLE_CATEGORIES.containsValue(category)) return category;
        }
        String lastWord = title.substring(title.lastIndexOf(' ') + 1);
        return TITLE_CATEGORIES.getOrDefault(lastWord, "");
    }

    private static String lower(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    @Builder
    record Row(String category, String color, String size, String waist, String inseam, String occasion,
            String material, String work, int price, int stock) {
    }
}
