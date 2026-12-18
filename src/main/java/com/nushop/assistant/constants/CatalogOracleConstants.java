package com.nushop.assistant.constants;

import java.util.Map;
import java.util.regex.Pattern;

public final class CatalogOracleConstants {
    public static final String CATALOG_PATH = "/data/catalog.json";
    public static final String TITLE = "title";
    public static final String ATTRIBUTES = "attributes";
    public static final String PRODUCT_ID = "product_id";
    public static final String VARIANTS = "variants";
    public static final String SKU = "sku";
    public static final String OPTIONS = "options";
    public static final String MATERIAL = "material";
    public static final String COLOR = "color";
    public static final String SIZE = "size";
    public static final String WAIST = "waist";
    public static final String INSEAM = "inseam";
    public static final String OCCASION = "occasion";
    public static final String WORK = "work";
    public static final String PRICE = "price";
    public static final String STOCK = "stock";
    public static final String CATEGORY_PATH = "category_path";

    public static final String ROW_KEY_SEPARATOR = "|";
    public static final String DUPLICATE_ROW_FORMAT = "Duplicate catalog row: %s";
    public static final String LEGACY_WAIST_PREFIX = "w";
    public static final String COTTON = "cotton";
    public static final String LEGACY_COTTON_REGEX = ".*\\b" + COTTON + "\\b.*";
    public static final Pattern LEGACY_TITLE = Pattern.compile("(?i)(.+) - (.+) - (XS|S|M|L|XL|XXL|W[0-9]+)");

    public static final String SHIRT = "shirt";
    public static final String SHIRTS = "shirts";
    public static final String KURTA = "kurta";
    public static final String KURTAS = "kurtas";
    public static final String DRESS = "dress";
    public static final String DRESSES = "dresses";
    public static final String TROUSERS = "trousers";
    public static final Map<String, String> TITLE_CATEGORIES = Map.of(
            SHIRT, SHIRTS, KURTA, KURTAS, DRESS, DRESSES, TROUSERS, TROUSERS);

    private CatalogOracleConstants() {
    }
}
