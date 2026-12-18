package com.nushop.assistant.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

final class CatalogOracle {
    private static final Pattern LEGACY_TITLE = Pattern.compile("(?i)(.+) - (.+) - (XS|S|M|L|XL|XXL|W[0-9]+)");
    private static final Map<String, String> TITLE_CATEGORIES = Map.of(
            "shirt", "shirts", "kurta", "kurtas", "dress", "dresses", "trousers", "trousers");

    static Map<String, Row> read(ObjectMapper json) throws IOException {
        Map<String, Row> rows = new LinkedHashMap<>();
        try (var input = CatalogOracle.class.getResourceAsStream("/data/catalog.json")) {
            for (JsonNode product : json.readTree(input)) {
                String title = lower(product.path("title").asText());
                var legacy = LEGACY_TITLE.matcher(title);
                boolean titleHasOptions = legacy.matches();
                String category = category(product, titleHasOptions ? legacy.group(1) : title);
                JsonNode attributes = product.path("attributes");
                for (JsonNode variant : product.path("variants")) {
                    JsonNode options = variant.path("options");
                    String suffix = titleHasOptions ? legacy.group(3) : "";
                    String color = lower(options.path("color").asText(titleHasOptions ? legacy.group(2) : ""));
                    String size = lower(options.path("size").asText(suffix.startsWith("w") ? "" : suffix));
                    String waist = options.path("waist").asText(suffix.startsWith("w") ? suffix.substring(1) : "");
                    String key = product.path("product_id").asText() + "|" + variant.path("sku").asText();
                    String material = lower(attributes.path("material").asText(""));
                    if (material.isEmpty() && titleHasOptions && legacy.group(1).matches(".*\\bcotton\\b.*")) {
                        material = "cotton";
                    }
                    Row row = new Row(category, color, size, waist, options.path("inseam").asText(""),
                            attributes.path("occasion").asText(""), material, attributes.path("work").asText(""),
                            variant.required("price").intValue(), variant.required("stock").intValue());
                    if (rows.putIfAbsent(key, row) != null) throw new IllegalStateException("Duplicate catalog row: " + key);
                }
            }
        }
        return rows;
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

    record Row(String category, String color, String size, String waist, String inseam, String occasion,
            String material, String work, int price, int stock) {
    }
}
