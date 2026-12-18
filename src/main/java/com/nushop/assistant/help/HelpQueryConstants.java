package com.nushop.assistant.help;

final class HelpQueryConstants {
    static final String WHOLE_WORD_PREFIX_REGEX = "\\b(?:";
    static final String WHOLE_WORD_SUFFIX_REGEX = ")\\b";

    static final String REFUND_TERMS = "refunds?";
    private static final String TRACKING_TERMS = "track(ing)?";
    static final String REFUND_STATUS_TERMS = TRACKING_TERMS + "|status|did .* go through";
    static final String ORDER_STATUS_TERMS = TRACKING_TERMS + "|order status|where (is|s) my order|has my order (shipped|dispatched)";
    static final String SHIPPING_DESTINATION_TERMS = "ship(ping)? to|deliver(y)? to|international|overseas|abroad|nepal";
    static final String COMPLAINT_TERMS = "rude|complaint|complain";
    static final String PHONE_NUMBER_TERMS = "phone number|telephone number";
    static final String CONTACT_TERMS = "contact|support|customer service";
    static final String SIZE_GUIDE_TERMS = "size (guide|chart)";
    static final String CANCELLATION_TERMS = "cancel(l?ing|l?ed|lation)?";
    static final String DAMAGED_TERMS = "damaged|wrong item";
    static final String REFUND_TIMELINE_TERMS = "when|how long|time|days|reach|receive|card|bank account";
    static final String UNSUPPORTED_PAYMENT_TERMS = "gift cards?|paypal|wallets?|bnpl|vouchers?|apple pay|google pay";
    static final String COUPON_TERMS = "coupons?|promo codes?";
    private static final String CASH_ON_DELIVERY_TERMS = "cod|cash on delivery";
    static final String COD_TERMS = CASH_ON_DELIVERY_TERMS + "|pay on delivery";
    static final String EMI_TERMS = "emi";
    static final String PAYMENT_TERMS = "payment methods?|payment options?|how (can|do) i pay|upi|credit cards?|debit cards?|net banking";
    static final String DELIVERY_TERMS = "delivery|deliver|arrive|arrival|shipping";
    static final String AFTER_DISPATCH_TERMS = "after dispatch|already (shipped|dispatched)|once dispatched";
    static final String BEFORE_DISPATCH_TERMS = "before dispatch|not (yet )?(shipped|dispatched)";
    static final String PERSONAL_REQUEST_TERMS = "my";
    static final String ACTIVE_COUPON_TERMS = "give me|active|today|any (codes?|coupons?)|what (is|s) (the|a|your) (coupon|promo) code";
    static final String SALE_ITEM_TERMS = "sale|discounted|marked down";
    static final String COD_ELIGIBILITY_TERMS = "my pincode|for my order|in my area|pin ?code [0-9]+";
    private static final String RETURN_ITEM_TERMS = "returns?|returning";
    static final String RETURN_TERMS = RETURN_ITEM_TERMS + "|" + REFUND_TERMS;
    static final String EXCHANGE_TERMS = "exchang(e|es|ing)|swap";
    static final String RETURN_OR_EXCHANGE_TERMS = RETURN_ITEM_TERMS + "|" + EXCHANGE_TERMS + "|" + REFUND_TERMS;
    static final String UNSUPPORTED_RETURN_TERMS = "store credit|gift cards?|in store|at the store|to the store";
    static final String UNSUPPORTED_EXCHANGE_TERMS = "colou?rs?|different (item|product|style)|another (item|product|style)";
    static final String PICKUP_TERMS = "pick ?up";
    static final String PICKUP_TIMELINE_TERMS = "when|how long|how soon|how many days|schedul(e|ed|ing)";
    static final String RETURN_COST_TERMS = "cost|fee|fees|free|charges?|shipping|" + PICKUP_TERMS;
    static final String START_RETURN_TERMS = "how (do|can|should) i|where (do|can) i|start|request|initiate";
    static final String EXPRESS_DELIVERY_TERMS = "express";
    static final String DELIVERY_COST_TERMS = "free|charges?|cost|fees?|how much|price";
    static final String DELAY_TERMS = "delays?|delayed|late|hasn?t arrived";
    static final String DELIVERY_TIMELINE_TERMS = "when|how long|how soon|times?|days|timelines?";
    static final String SHIRT_TERMS = "shirts?";
    static final String TROUSER_TERMS = "trousers?";
    static final String KURTA_OR_DRESS_TERMS = "kurtas?|dress(es)?";

    static final String HELP_INTENT_TERMS = RETURN_OR_EXCHANGE_TERMS + "|deliver(y|ed)?|shipping|ship|"
            + "pay(ment|ments)?|accept|" + CASH_ON_DELIVERY_TERMS + "|" + EMI_TERMS + "|upi|" + CANCELLATION_TERMS
            + "|" + DAMAGED_TERMS + "|" + COUPON_TERMS + "|" + SIZE_GUIDE_TERMS
            + "|telephone number|support|contact|complaint|phone number|customer service|"
            + ORDER_STATUS_TERMS + "|order arriv(e|ed)";

    private HelpQueryConstants() {
    }
}
