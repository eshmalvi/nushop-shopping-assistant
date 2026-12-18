package com.nushop.assistant.evaluation;

import java.util.Map;
import java.util.regex.Pattern;

final class CatalogOracleConstants {
    static final String CATALOG_PATH = "/data/catalog.json";
    static final String TITLE = "title";
    static final String ATTRIBUTES = "attributes";
    static final String PRODUCT_ID = "product_id";
    static final String VARIANTS = "variants";
    static final String SKU = "sku";
    static final String OPTIONS = "options";
    static final String MATERIAL = "material";
    static final String COLOR = "color";
    static final String SIZE = "size";
    static final String WAIST = "waist";
    static final String INSEAM = "inseam";
    static final String OCCASION = "occasion";
    static final String WORK = "work";
    static final String PRICE = "price";
    static final String STOCK = "stock";
    static final String CATEGORY_PATH = "category_path";

    static final String ROW_KEY_SEPARATOR = "|";
    static final String DUPLICATE_ROW_FORMAT = "Duplicate catalog row: %s";
    static final String LEGACY_WAIST_PREFIX = "w";
    static final String COTTON = "cotton";
    static final String LEGACY_COTTON_REGEX = ".*\\b" + COTTON + "\\b.*";
    static final Pattern LEGACY_TITLE = Pattern.compile("(?i)(.+) - (.+) - (XS|S|M|L|XL|XXL|W[0-9]+)");

    static final String SHIRT = "shirt";
    static final String SHIRTS = "shirts";
    static final String KURTA = "kurta";
    static final String KURTAS = "kurtas";
    static final String DRESS = "dress";
    static final String DRESSES = "dresses";
    static final String TROUSERS = "trousers";
    static final Map<String, String> TITLE_CATEGORIES = Map.of(
            SHIRT, SHIRTS, KURTA, KURTAS, DRESS, DRESSES, TROUSERS, TROUSERS);

    private CatalogOracleConstants() {
    }
}
