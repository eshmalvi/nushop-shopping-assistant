package com.nushop.assistant.constants;

public final class HelpConstants {
    public static final String CONTACT_ARTICLE = "HC-011";
    public static final String CANCELLATION_ARTICLE = "HC-004";
    public static final String DAMAGED_ARTICLE = "HC-007";
    public static final String REFUND_ARTICLE = "HC-003";
    public static final String RETURNS_ARTICLE = "HC-014";
    public static final String COUPON_ARTICLE = "HC-010";
    public static final String COD_ARTICLE = "HC-008";
    public static final String PAYMENT_ARTICLE = "HC-006";
    public static final String DELIVERY_CHARGES_ARTICLE = "HC-001";
    public static final String DELIVERY_TIMELINES_ARTICLE = "HC-002";
    public static final String SIZE_GUIDE_ARTICLE = "HC-005";
    public static final String AFTER_DISPATCH = "After dispatch";
    public static final String BEFORE_DISPATCH = "Before dispatch";
    public static final String WHAT_TO_DO = "What to do";
    public static final String WHAT_HAPPENS_NEXT = "What happens next";
    public static final String AFTER_ITEM_RECEIVED = "After we receive the item";
    public static final String MONEY_REACHES_YOU = "When the money reaches you";
    public static final String SALE_ITEMS = "Sale items";
    public static final String USING_COUPON = "Using a coupon";
    public static final String EMI_SECTION = "EMI";
    public static final String ACCEPTED_PAYMENTS = "What we accept";
    public static final String HOW_TO_START = "How to start one";
    public static final String EXCHANGE_SIZE = "Exchanging for a different size";
    public static final String RETURN_REFUND = "Returning for a refund";
    public static final String EXPRESS_DELIVERY = "Express delivery";
    public static final String FREE_DELIVERY = "When delivery is free";
    public static final String DELAYS = "Delays";
    public static final String STANDARD_DELIVERY = "Standard delivery";
    public static final String MENS_SHIRTS = "Men's shirts";
    public static final String MENS_TROUSERS = "Men's trousers";
    public static final String WOMENS_KURTAS_DRESSES = "Women's kurtas and dresses";
    public static final String ORDER_STATUS_MESSAGE = "I don't know your order status. Check My Orders or contact store support.";
    public static final String COMPLAINT_MESSAGE = "I cannot investigate the incident here. Please contact store support.\n\n";
    public static final String PHONE_MESSAGE = "The help article does not list a phone number. Here are the published support options:\n\n";
    public static final String REFUND_STATUS_MESSAGE = "I cannot see your refund status. General refund timelines:\n\n";
    public static final String COD_ELIGIBILITY_MESSAGE = "I cannot check whether your order or pincode is eligible. General policy:\n\n";
    public static final String PICKUP_STATUS_MESSAGE = "I cannot see your pickup appointment. General policy:\n\n";
    public static final String LATE_ORDER_MESSAGE = "I cannot see why an individual order is late. General policy:\n\n";
    public static final String DELIVERY_STATUS_MESSAGE = "I cannot see your order status. General delivery timelines:\n\n";
    public static final String UNKNOWN_MESSAGE = "I don't know from the available help articles. Please contact store support.";

    public static final String HELP_ARTICLE_RESOURCES = "classpath*:data/help_centre/*.md";
    public static final String FRONTMATTER_SEPARATOR_REGEX = "(?m)^---[ \t]*$";
    public static final String STATUS_KEY = "status";
    public static final String CURRENT_STATUS = "current";
    public static final String ARTICLE_ID_KEY = "article_id";
    public static final String TITLE_KEY = "title";
    public static final String URL_KEY = "url";
    public static final String VERSION_KEY = "version";
    public static final String METADATA_KEY_SEPARATOR = ":";
    public static final String SECTION_HEADING_PREFIX = "## ";
    public static final String URL_ANCHOR_SEPARATOR = "#";
    public static final String NON_ANCHOR_CHARACTER_REGEX = "[^a-z0-9 -]";
    public static final char ANCHOR_WORD_SEPARATOR = '-';
    public static final String BOLD_MARKER = "**";
    public static final String CITATION_FORMAT = "\nSource: %s | %s | version %s | %s";

    private HelpConstants() {
    }
}
