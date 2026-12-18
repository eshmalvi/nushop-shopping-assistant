package com.nushop.assistant.help;

final class HelpConstants {
    static final String CONTACT_ARTICLE = "HC-011";
    static final String CANCELLATION_ARTICLE = "HC-004";
    static final String DAMAGED_ARTICLE = "HC-007";
    static final String REFUND_ARTICLE = "HC-003";
    static final String RETURNS_ARTICLE = "HC-014";
    static final String COUPON_ARTICLE = "HC-010";
    static final String COD_ARTICLE = "HC-008";
    static final String PAYMENT_ARTICLE = "HC-006";
    static final String DELIVERY_CHARGES_ARTICLE = "HC-001";
    static final String DELIVERY_TIMELINES_ARTICLE = "HC-002";
    static final String SIZE_GUIDE_ARTICLE = "HC-005";
    static final String AFTER_DISPATCH = "After dispatch";
    static final String BEFORE_DISPATCH = "Before dispatch";
    static final String WHAT_TO_DO = "What to do";
    static final String WHAT_HAPPENS_NEXT = "What happens next";
    static final String AFTER_ITEM_RECEIVED = "After we receive the item";
    static final String MONEY_REACHES_YOU = "When the money reaches you";
    static final String SALE_ITEMS = "Sale items";
    static final String USING_COUPON = "Using a coupon";
    static final String EMI_SECTION = "EMI";
    static final String ACCEPTED_PAYMENTS = "What we accept";
    static final String HOW_TO_START = "How to start one";
    static final String EXCHANGE_SIZE = "Exchanging for a different size";
    static final String RETURN_REFUND = "Returning for a refund";
    static final String EXPRESS_DELIVERY = "Express delivery";
    static final String FREE_DELIVERY = "When delivery is free";
    static final String DELAYS = "Delays";
    static final String STANDARD_DELIVERY = "Standard delivery";
    static final String MENS_SHIRTS = "Men's shirts";
    static final String MENS_TROUSERS = "Men's trousers";
    static final String WOMENS_KURTAS_DRESSES = "Women's kurtas and dresses";
    static final String ORDER_STATUS_MESSAGE = "I don't know your order status. Check My Orders or contact store support.";
    static final String COMPLAINT_MESSAGE = "I cannot investigate the incident here. Please contact store support.\n\n";
    static final String PHONE_MESSAGE = "The help article does not list a phone number. Here are the published support options:\n\n";
    static final String REFUND_STATUS_MESSAGE = "I cannot see your refund status. General refund timelines:\n\n";
    static final String COD_ELIGIBILITY_MESSAGE = "I cannot check whether your order or pincode is eligible. General policy:\n\n";
    static final String PICKUP_STATUS_MESSAGE = "I cannot see your pickup appointment. General policy:\n\n";
    static final String LATE_ORDER_MESSAGE = "I cannot see why an individual order is late. General policy:\n\n";
    static final String DELIVERY_STATUS_MESSAGE = "I cannot see your order status. General delivery timelines:\n\n";
    static final String UNKNOWN_MESSAGE = "I don't know from the available help articles. Please contact store support.";

    static final String HELP_ARTICLE_RESOURCES = "classpath*:data/help_centre/*.md";
    static final String FRONTMATTER_SEPARATOR_REGEX = "(?m)^---[ \t]*$";
    static final String STATUS_KEY = "status";
    static final String CURRENT_STATUS = "current";
    static final String ARTICLE_ID_KEY = "article_id";
    static final String TITLE_KEY = "title";
    static final String URL_KEY = "url";
    static final String VERSION_KEY = "version";
    static final String METADATA_KEY_SEPARATOR = ":";
    static final String SECTION_HEADING_PREFIX = "## ";
    static final String URL_ANCHOR_SEPARATOR = "#";
    static final String NON_ANCHOR_CHARACTER_REGEX = "[^a-z0-9 -]";
    static final char ANCHOR_WORD_SEPARATOR = '-';
    static final String BOLD_MARKER = "**";
    static final String CITATION_FORMAT = "\nSource: %s | %s | version %s | %s";

    private HelpConstants() {
    }
}
