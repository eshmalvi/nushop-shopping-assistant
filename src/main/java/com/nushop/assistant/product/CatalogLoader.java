package com.nushop.assistant.product;

import static com.nushop.assistant.constants.ProductConstants.ATTRIBUTES;
import static com.nushop.assistant.constants.ProductConstants.CATALOG_PATH;
import static com.nushop.assistant.constants.ProductConstants.CATEGORIES;
import static com.nushop.assistant.constants.ProductConstants.CATEGORY_PATH;
import static com.nushop.assistant.constants.ProductConstants.COLOR;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_PREFIX_REGEX;
import static com.nushop.assistant.constants.ProductConstants.CONTAINS_WORD_SUFFIX_REGEX;
import static com.nushop.assistant.constants.ProductConstants.CUT;
import static com.nushop.assistant.constants.ProductConstants.Category;
import static com.nushop.assistant.constants.ProductConstants.EMBELLISHMENT;
import static com.nushop.assistant.constants.ProductConstants.FIT;
import static com.nushop.assistant.constants.ProductConstants.INSEAM;
import static com.nushop.assistant.constants.ProductConstants.KURTAS;
import static com.nushop.assistant.constants.ProductConstants.LEGACY_KURTA_CUT;
import static com.nushop.assistant.constants.ProductConstants.LEGACY_SIZE_REGEX;
import static com.nushop.assistant.constants.ProductConstants.LEGACY_STRAIGHT_KURTA;
import static com.nushop.assistant.constants.ProductConstants.LEGACY_TITLE_SEPARATOR;
import static com.nushop.assistant.constants.ProductConstants.LEGACY_WAIST_REGEX;
import static com.nushop.assistant.constants.ProductConstants.MATERIAL;
import static com.nushop.assistant.constants.ProductConstants.MATERIALS;
import static com.nushop.assistant.constants.ProductConstants.MISSING_CATALOG;
import static com.nushop.assistant.constants.ProductConstants.OCCASION;
import static com.nushop.assistant.constants.ProductConstants.OPTIONS;
import static com.nushop.assistant.constants.ProductConstants.PATTERN;
import static com.nushop.assistant.constants.ProductConstants.PRICE;
import static com.nushop.assistant.constants.ProductConstants.PRODUCT_ID;
import static com.nushop.assistant.constants.ProductConstants.SIZE;
import static com.nushop.assistant.constants.ProductConstants.SKU;
import static com.nushop.assistant.constants.ProductConstants.SLEEVE;
import static com.nushop.assistant.constants.ProductConstants.STOCK;
import static com.nushop.assistant.constants.ProductConstants.TITLE;
import static com.nushop.assistant.constants.ProductConstants.VARIANTS;
import static com.nushop.assistant.constants.ProductConstants.WAIST;
import static com.nushop.assistant.constants.ProductConstants.WORK;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Order(1)
public class CatalogLoader implements ApplicationRunner {
    private final VariantRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        InputStream input = getClass().getResourceAsStream(CATALOG_PATH);
        if (input == null) {
            throw new IllegalStateException(MISSING_CATALOG);
        }
        List<Variant> variants = new ArrayList<>();
        try (input) {
            for (JsonNode product : objectMapper.readTree(input)) {
                for (JsonNode option : product.path(VARIANTS)) {
                    variants.add(readVariant(product, option));
                }
            }
        }
        repository.saveAll(variants);
    }

    private Variant readVariant(JsonNode product, JsonNode option) {
        Variant variant = new Variant();
        variant.productId = text(product, PRODUCT_ID);
        variant.title = text(product, TITLE);
        variant.sku = text(option, SKU);
        variant.price = option.required(PRICE).asInt();
        variant.stock = option.required(STOCK).asInt();

        JsonNode attributes = product.path(ATTRIBUTES);
        JsonNode options = option.path(OPTIONS);
        variant.category = category(product.path(CATEGORY_PATH), variant.title);
        variant.material = text(attributes, MATERIAL);
        variant.occasion = text(attributes, OCCASION);
        variant.sleeve = text(attributes, SLEEVE);
        boolean kurta = KURTAS.equals(variant.category);
        variant.fit = text(attributes, kurta ? CUT : FIT);
        variant.pattern = text(attributes, kurta ? WORK : PATTERN);
        variant.decoration = text(attributes, WORK);
        if (variant.decoration == null) {
            variant.decoration = text(attributes, EMBELLISHMENT);
        }
        variant.color = text(options, COLOR);
        variant.size = text(options, SIZE);
        variant.waist = number(options, WAIST);
        variant.inseam = number(options, INSEAM);

        String[] titleParts = variant.title.split(LEGACY_TITLE_SEPARATOR);
        if (titleParts.length == 3) {
            if (variant.material == null) {
                variant.material = materialFromTitle(titleParts[0]);
            }
            if (kurta && variant.fit == null && titleParts[0].toLowerCase(Locale.ROOT).contains(LEGACY_STRAIGHT_KURTA)) {
                variant.fit = LEGACY_KURTA_CUT;
            }
            if (variant.color == null) {
                variant.color = titleParts[1];
            }
            String lastPart = titleParts[2].trim().toUpperCase(Locale.ROOT);
            if (variant.size == null && lastPart.matches(LEGACY_SIZE_REGEX)) {
                variant.size = lastPart;
            }
            if (variant.waist == null && lastPart.matches(LEGACY_WAIST_REGEX)) {
                variant.waist = Integer.parseInt(lastPart.substring(1));
            }
        }
        return variant;
    }

    private String category(JsonNode path, String title) {
        for (JsonNode part : path) {
            if (!part.isNull()) {
                String value = part.asText().toLowerCase(Locale.ROOT);
                if (CATEGORIES.stream().anyMatch(category -> category.name().equals(value))) return value;
            }
        }
        String lowerTitle = title.toLowerCase(Locale.ROOT);
        for (Category category : CATEGORIES) {
            if (lowerTitle.matches(CONTAINS_WORD_PREFIX_REGEX + category.pattern() + CONTAINS_WORD_SUFFIX_REGEX)) return category.name();
        }
        return null;
    }

    private String materialFromTitle(String title) {
        String lowerTitle = title.toLowerCase(Locale.ROOT);
        for (String material : MATERIALS) {
            if (lowerTitle.matches(CONTAINS_WORD_PREFIX_REGEX + material + CONTAINS_WORD_SUFFIX_REGEX)) {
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
