package com.nushop.assistant.constants;

public final class HelpQueryConstants {
    public static final String WHOLE_WORD_PREFIX_REGEX = "\\b(?:";
    public static final String WHOLE_WORD_SUFFIX_REGEX = ")\\b";

    public static final String REFUND_TERMS = "refunds?";
    private static final String TRACKING_TERMS = "track(ing)?";
    public static final String REFUND_STATUS_TERMS = TRACKING_TERMS + "|status|did .* go through";
    public static final String ORDER_STATUS_TERMS = TRACKING_TERMS + "|order status|where (is|s) my order|has my order (shipped|dispatched)";
    public static final String SHIPPING_DESTINATION_TERMS = "ship(ping)? to|deliver(y)? to|international|overseas|abroad|nepal";
    public static final String COMPLAINT_TERMS = "rude|complaint|complain";
    public static final String PHONE_NUMBER_TERMS = "phone number|telephone number";
    public static final String CONTACT_TERMS = "contact|support|customer service";
    public static final String SIZE_GUIDE_TERMS = "size (guide|chart)";
    public static final String CANCELLATION_TERMS = "cancel(l?ing|l?ed|lation)?";
    public static final String DAMAGED_TERMS = "damaged|wrong item";
    public static final String REFUND_TIMELINE_TERMS = "when|how long|time|days|reach|receive|card|bank account";
    public static final String UNSUPPORTED_PAYMENT_TERMS = "gift cards?|paypal|wallets?|bnpl|vouchers?|apple pay|google pay";
    public static final String COUPON_TERMS = "coupons?|promo codes?";
    private static final String CASH_ON_DELIVERY_TERMS = "cod|cash on delivery";
    public static final String COD_TERMS = CASH_ON_DELIVERY_TERMS + "|pay on delivery";
    public static final String EMI_TERMS = "emi";
    public static final String PAYMENT_TERMS = "payment methods?|payment options?|how (can|do) i pay|upi|credit cards?|debit cards?|net banking";
    public static final String DELIVERY_TERMS = "delivery|deliver|arrive|arrival|shipping";
    public static final String AFTER_DISPATCH_TERMS = "after dispatch|already (shipped|dispatched)|once dispatched";
    public static final String BEFORE_DISPATCH_TERMS = "before dispatch|not (yet )?(shipped|dispatched)";
    public static final String PERSONAL_REQUEST_TERMS = "my";
    public static final String ACTIVE_COUPON_TERMS = "give me|active|today|any (codes?|coupons?)|what (is|s) (the|a|your) (coupon|promo) code";
    public static final String SALE_ITEM_TERMS = "sale|discounted|marked down";
    public static final String COD_ELIGIBILITY_TERMS = "my pincode|for my order|in my area|pin ?code [0-9]+";
    private static final String RETURN_ITEM_TERMS = "returns?|returning";
    public static final String RETURN_TERMS = RETURN_ITEM_TERMS + "|" + REFUND_TERMS;
    public static final String EXCHANGE_TERMS = "exchang(e|es|ing)|swap";
    public static final String RETURN_OR_EXCHANGE_TERMS = RETURN_ITEM_TERMS + "|" + EXCHANGE_TERMS + "|" + REFUND_TERMS;
    public static final String UNSUPPORTED_RETURN_TERMS = "store credit|gift cards?|in store|at the store|to the store";
    public static final String UNSUPPORTED_EXCHANGE_TERMS = "colou?rs?|different (item|product|style)|another (item|product|style)";
    public static final String PICKUP_TERMS = "pick ?up";
    public static final String PICKUP_TIMELINE_TERMS = "when|how long|how soon|how many days|schedul(e|ed|ing)";
    public static final String RETURN_COST_TERMS = "cost|fee|fees|free|charges?|shipping|" + PICKUP_TERMS;
    public static final String START_RETURN_TERMS = "how (do|can|should) i|where (do|can) i|start|request|initiate";
    public static final String EXPRESS_DELIVERY_TERMS = "express";
    public static final String DELIVERY_COST_TERMS = "free|charges?|cost|fees?|how much|price";
    public static final String DELAY_TERMS = "delays?|delayed|late|hasn?t arrived";
    public static final String DELIVERY_TIMELINE_TERMS = "when|how long|how soon|times?|days|timelines?";
    public static final String SHIRT_TERMS = "shirts?";
    public static final String TROUSER_TERMS = "trousers?";
    public static final String KURTA_OR_DRESS_TERMS = "kurtas?|dress(es)?";

    public static final String HELP_INTENT_TERMS = RETURN_OR_EXCHANGE_TERMS + "|deliver(y|ed)?|shipping|ship|"
            + "pay(ment|ments)?|accept|" + CASH_ON_DELIVERY_TERMS + "|" + EMI_TERMS + "|upi|" + CANCELLATION_TERMS
            + "|" + DAMAGED_TERMS + "|" + COUPON_TERMS + "|" + SIZE_GUIDE_TERMS
            + "|telephone number|support|contact|complaint|phone number|customer service|"
            + ORDER_STATUS_TERMS + "|order arriv(e|ed)";

    private HelpQueryConstants() {
    }
}
