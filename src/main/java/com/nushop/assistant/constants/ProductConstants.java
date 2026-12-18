package com.nushop.assistant.constants;

import java.util.List;
import java.util.regex.Pattern;

public final class ProductConstants {
    public static final String SHIRTS = "shirts";
    public static final String TROUSERS = "trousers";
    public static final String KURTAS = "kurtas";
    public static final String DRESSES = "dresses";
    public static final String COTTON = "cotton";
    public static final String LINEN = "linen";
    public static final String WEDDING = "wedding";
    public static final String FESTIVE = "festive";
    public static final String SEQUIN = "sequin";
    public static final String BEADED = "beaded";
    public static final String UP_TO = "up to";
    public static final String AT_MOST = "at most";
    public static final String WITHIN = "within";
    public static final String MAXIMUM = "maximum";
    public static final String MAX = "max";
    public static final String AT_LEAST = "at least";
    public static final String MINIMUM = "minimum";
    public static final String MIN = "min";
    public static final String MULTIPLE_CATEGORIES = "multiple categories";
    public static final String MULTIPLE_COLORS = "multiple colors";
    public static final String MULTIPLE_MATERIALS = "multiple materials";
    public static final String CATALOG_PATH = "/data/catalog.json";
    public static final String PRODUCT_ID = "product_id";
    public static final String TITLE = "title";
    public static final String SKU = "sku";
    public static final String PRICE = "price";
    public static final String STOCK = "stock";
    public static final String VARIANTS = "variants";
    public static final String ATTRIBUTES = "attributes";
    public static final String OPTIONS = "options";
    public static final String CATEGORY_PATH = "category_path";
    public static final String MATERIAL = "material";
    public static final String OCCASION = "occasion";
    public static final String SLEEVE = "sleeve";
    public static final String CUT = "cut";
    public static final String FIT = "fit";
    public static final String WORK = "work";
    public static final String PATTERN = "pattern";
    public static final String EMBELLISHMENT = "embellishment";
    public static final String COLOR = "color";
    public static final String SIZE = "size";
    public static final String WAIST = "waist";
    public static final String INSEAM = "inseam";
    public static final String CATEGORY = "category";
    public static final String DECORATION = "decoration";
    public static final String EXCLUDED_DECORATION = "exclude decoration";
    public static final String LOWER_PRICE_FIRST = "lower price first";
    public static final String WEDDING_OR_FESTIVE = "wedding or festive";
    public static final String NOT_TOO_FLASHY = "not too flashy";
    public static final String NAVY = "navy";
    public static final String OFF_WHITE = "off white";
    public static final List<Category> CATEGORIES = List.of(
            new Category("shirts?", SHIRTS), new Category("trousers?", TROUSERS),
            new Category("kurtas?", KURTAS), new Category("dress(?:es)?", DRESSES));
    public static final List<String> COLORS = List.of("sky blue", OFF_WHITE, "charcoal", "emerald", "mustard",
            "maroon", "indigo", "orange", "purple", "beige", "black", "blush", "ivory", NAVY,
            "olive", "white", "rust", "teal", "blue", "red", "green", "pink", "yellow");
    public static final List<String> MATERIALS = List.of("polyester blend", "stretch cotton", "cotton twill",
            "cotton silk", "cotton blend", "oxford cotton", "linen blend", "chanderi", "chiffon",
            COTTON, "crepe", "georgette", "khadi", LINEN, "poplin", "rayon", "satin");

    public static final String VARIANT_TABLE = "variants";
    public static final String MISSING_CATALOG = "Catalog data/catalog.json is missing";
    public static final String LEGACY_TITLE_SEPARATOR = " - ";
    public static final String LEGACY_KURTA_CUT = "straight";
    public static final String LEGACY_STRAIGHT_KURTA = LEGACY_KURTA_CUT + " kurta";
    public static final String LEGACY_SIZE_REGEX = "XS|S|M|L|XL|XXL";
    public static final String LEGACY_WAIST_REGEX = "W[0-9]+";
    public static final String WORD_BOUNDARY_REGEX = "\\b";
    public static final String CONTAINS_WORD_PREFIX_REGEX = ".*" + WORD_BOUNDARY_REGEX;
    public static final String CONTAINS_WORD_SUFFIX_REGEX = WORD_BOUNDARY_REGEX + ".*";
    public static final Pattern COTTON_WORD_PATTERN = Pattern.compile(CONTAINS_WORD_PREFIX_REGEX + COTTON + CONTAINS_WORD_SUFFIX_REGEX);
    public static final Pattern LINEN_WORD_PATTERN = Pattern.compile(CONTAINS_WORD_PREFIX_REGEX + LINEN + CONTAINS_WORD_SUFFIX_REGEX);
    public static final String PRICE_FILTER_FORMAT = PRICE + " %s %s";
    public static final String ATTRIBUTE_FILTER_FORMAT = "%s=%s";
    public static final String LESS_THAN = "<";
    public static final String AT_MOST_OPERATOR = "<=";
    public static final String GREATER_THAN = ">";
    public static final String AT_LEAST_OPERATOR = ">=";

    private ProductConstants() {
    }

    public record Category(String pattern, String name) {
    }
}
