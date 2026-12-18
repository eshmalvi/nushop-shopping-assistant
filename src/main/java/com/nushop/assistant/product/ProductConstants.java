package com.nushop.assistant.product;

import java.util.List;

final class ProductConstants {
    static final String SHIRTS = "shirts";
    static final String TROUSERS = "trousers";
    static final String KURTAS = "kurtas";
    static final String DRESSES = "dresses";
    static final String COTTON = "cotton";
    static final String LINEN = "linen";
    static final String WEDDING = "wedding";
    static final String FESTIVE = "festive";
    static final String SEQUIN = "sequin";
    static final String BEADED = "beaded";
    static final String UP_TO = "up to";
    static final String AT_MOST = "at most";
    static final String WITHIN = "within";
    static final String MAXIMUM = "maximum";
    static final String MAX = "max";
    static final String AT_LEAST = "at least";
    static final String MINIMUM = "minimum";
    static final String MIN = "min";
    static final String MULTIPLE_CATEGORIES = "multiple categories";
    static final String MULTIPLE_COLORS = "multiple colors";
    static final String MULTIPLE_MATERIALS = "multiple materials";
    static final String CATALOG_PATH = "/data/catalog.json";
    static final String PRODUCT_ID = "product_id";
    static final String TITLE = "title";
    static final String SKU = "sku";
    static final String PRICE = "price";
    static final String STOCK = "stock";
    static final String VARIANTS = "variants";
    static final String ATTRIBUTES = "attributes";
    static final String OPTIONS = "options";
    static final String CATEGORY_PATH = "category_path";
    static final String MATERIAL = "material";
    static final String OCCASION = "occasion";
    static final String SLEEVE = "sleeve";
    static final String CUT = "cut";
    static final String FIT = "fit";
    static final String WORK = "work";
    static final String PATTERN = "pattern";
    static final String EMBELLISHMENT = "embellishment";
    static final String COLOR = "color";
    static final String SIZE = "size";
    static final String WAIST = "waist";
    static final String INSEAM = "inseam";
    static final String CATEGORY = "category";
    static final String DECORATION = "decoration";
    static final String EXCLUDED_DECORATION = "exclude decoration";
    static final String LOWER_PRICE_FIRST = "lower price first";
    static final String WEDDING_OR_FESTIVE = "wedding or festive";
    static final String NOT_TOO_FLASHY = "not too flashy";
    static final String NAVY = "navy";
    static final String OFF_WHITE = "off white";
    static final List<Category> CATEGORIES = List.of(
            new Category("shirts?", SHIRTS), new Category("trousers?", TROUSERS),
            new Category("kurtas?", KURTAS), new Category("dress(?:es)?", DRESSES));
    static final List<String> COLORS = List.of("sky blue", OFF_WHITE, "charcoal", "emerald", "mustard",
            "maroon", "indigo", "orange", "purple", "beige", "black", "blush", "ivory", NAVY,
            "olive", "white", "rust", "teal", "blue", "red", "green", "pink", "yellow");
    static final List<String> MATERIALS = List.of("polyester blend", "stretch cotton", "cotton twill",
            "cotton silk", "cotton blend", "oxford cotton", "linen blend", "chanderi", "chiffon",
            COTTON, "crepe", "georgette", "khadi", LINEN, "poplin", "rayon", "satin");

    static final String VARIANT_TABLE = "variants";
    static final String MISSING_CATALOG = "Catalog data/catalog.json is missing";
    static final String LEGACY_TITLE_SEPARATOR = " - ";
    static final String LEGACY_KURTA_CUT = "straight";
    static final String LEGACY_STRAIGHT_KURTA = LEGACY_KURTA_CUT + " kurta";
    static final String LEGACY_SIZE_REGEX = "XS|S|M|L|XL|XXL";
    static final String LEGACY_WAIST_REGEX = "W[0-9]+";
    static final String WORD_BOUNDARY_REGEX = "\\b";
    static final String CONTAINS_WORD_PREFIX_REGEX = ".*" + WORD_BOUNDARY_REGEX;
    static final String CONTAINS_WORD_SUFFIX_REGEX = WORD_BOUNDARY_REGEX + ".*";
    static final String COTTON_WORD_REGEX = CONTAINS_WORD_PREFIX_REGEX + COTTON + CONTAINS_WORD_SUFFIX_REGEX;
    static final String LINEN_WORD_REGEX = CONTAINS_WORD_PREFIX_REGEX + LINEN + CONTAINS_WORD_SUFFIX_REGEX;
    static final String PRICE_FILTER_FORMAT = PRICE + " %s %s";
    static final String ATTRIBUTE_FILTER_FORMAT = "%s=%s";
    static final String LESS_THAN = "<";
    static final String AT_MOST_OPERATOR = "<=";
    static final String GREATER_THAN = ">";
    static final String AT_LEAST_OPERATOR = ">=";

    private ProductConstants() {
    }

    record Category(String pattern, String name) {
    }
}
