package com.nushop.assistant.product;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class CatalogLoader implements ApplicationRunner {
    private final VariantRepository repository;
    private final ObjectMapper objectMapper;

    public CatalogLoader(VariantRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        InputStream input = getClass().getResourceAsStream("/data/catalog.json");
        if (input == null) {
            throw new IllegalStateException("Catalog data/catalog.json is missing");
        }
        List<Variant> variants = new ArrayList<>();
        try (input) {
            for (JsonNode product : objectMapper.readTree(input)) {
                for (JsonNode option : product.path("variants")) {
                    variants.add(readVariant(product, option));
                }
            }
        }
        repository.saveAll(variants);
    }

    private Variant readVariant(JsonNode product, JsonNode option) {
        Variant variant = new Variant();
        variant.productId = text(product, "product_id");
        variant.title = text(product, "title");
        variant.sku = text(option, "sku");
        variant.price = option.required("price").asInt();
        variant.stock = option.required("stock").asInt();

        JsonNode attributes = product.path("attributes");
        JsonNode options = option.path("options");
        variant.category = category(product.path("category_path"), variant.title);
        variant.material = text(attributes, "material");
        variant.occasion = text(attributes, "occasion");
        variant.sleeve = text(attributes, "sleeve");
        boolean kurta = "kurtas".equals(variant.category);
        variant.fit = text(attributes, kurta ? "cut" : "fit");
        variant.pattern = text(attributes, kurta ? "work" : "pattern");
        variant.decoration = text(attributes, "work");
        if (variant.decoration == null) {
            variant.decoration = text(attributes, "embellishment");
        }
        variant.color = text(options, "color");
        variant.size = text(options, "size");
        variant.waist = number(options, "waist");
        variant.inseam = number(options, "inseam");

        String[] titleParts = variant.title.split(" - ");
        if (titleParts.length == 3) {
            if (variant.material == null) {
                variant.material = materialFromTitle(titleParts[0]);
            }
            if (kurta && variant.fit == null && titleParts[0].toLowerCase(Locale.ROOT).contains("straight kurta")) {
                variant.fit = "straight";
            }
            if (variant.color == null) {
                variant.color = titleParts[1];
            }
            String lastPart = titleParts[2].trim().toUpperCase(Locale.ROOT);
            if (variant.size == null && lastPart.matches("XS|S|M|L|XL|XXL")) {
                variant.size = lastPart;
            }
            if (variant.waist == null && lastPart.matches("W[0-9]+")) {
                variant.waist = Integer.parseInt(lastPart.substring(1));
            }
        }
        return variant;
    }

    private String category(JsonNode path, String title) {
        for (JsonNode part : path) {
            if (!part.isNull()) {
                String value = part.asText().toLowerCase(Locale.ROOT);
                if (value.equals("shirts") || value.equals("trousers")
                        || value.equals("kurtas") || value.equals("dresses")) {
                    return value;
                }
            }
        }
        String lowerTitle = title.toLowerCase(Locale.ROOT);
        if (lowerTitle.matches(".*\\bshirts?\\b.*")) return "shirts";
        if (lowerTitle.matches(".*\\btrousers?\\b.*")) return "trousers";
        if (lowerTitle.matches(".*\\bkurtas?\\b.*")) return "kurtas";
        if (lowerTitle.matches(".*\\bdress(?:es)?\\b.*")) return "dresses";
        return null;
    }

    private String materialFromTitle(String title) {
        String lowerTitle = title.toLowerCase(Locale.ROOT);
        String[] materials = {"polyester blend", "stretch cotton", "cotton twill", "cotton silk",
                "cotton blend", "oxford cotton", "linen blend", "chanderi", "chiffon", "cotton",
                "crepe", "georgette", "khadi", "linen", "poplin", "rayon", "satin"};
        for (String material : materials) {
            if (lowerTitle.matches(".*\\b" + material + "\\b.*")) {
                return material;
            }
        }
        return null;
    }

    private String text(JsonNode node, String key) {
        JsonNode value = node.get(key);
        return value == null || value.isNull() ? null : value.asText();
    }

    private Integer number(JsonNode node, String key) {
        JsonNode value = node.get(key);
        return value == null || value.isNull() ? null : value.asInt();
    }
}
