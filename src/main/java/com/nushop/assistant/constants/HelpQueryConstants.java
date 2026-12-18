package com.nushop.assistant.constants;

import java.util.regex.Pattern;

public final class HelpQueryConstants {
    public static final String WHOLE_WORD_PREFIX_REGEX = "\\b(?:";
    public static final String WHOLE_WORD_SUFFIX_REGEX = ")\\b";

    private static final String REFUND_REGEX = "refunds?";
    private static final String TRACKING_TERMS = "track(ing)?";
    public static final Pattern REFUND_STATUS_TERMS = wholeWord(TRACKING_TERMS + "|status|did .* go through");
    private static final String ORDER_STATUS_REGEX = TRACKING_TERMS + "|order status|where (is|s) my order|has my order (shipped|dispatched)";
    public static final Pattern SHIPPING_DESTINATION_TERMS = wholeWord("ship(ping)? to|deliver(y)? to|international|overseas|abroad|nepal");
    public static final Pattern COMPLAINT_TERMS = wholeWord("rude|complaint|complain");
    public static final Pattern PHONE_NUMBER_TERMS = wholeWord("phone number|telephone number");
    public static final Pattern CONTACT_TERMS = wholeWord("contact|support|customer service");
    private static final String SIZE_GUIDE_REGEX = "size (guide|chart)";
    private static final String CANCELLATION_REGEX = "cancel(l?ing|l?ed|lation)?";
    private static final String DAMAGED_REGEX = "damaged|wrong item";
    public static final Pattern REFUND_TIMELINE_TERMS = wholeWord("when|how long|time|days|reach|receive|card|bank account");
    public static final Pattern UNSUPPORTED_PAYMENT_TERMS = wholeWord("gift cards?|paypal|wallets?|bnpl|vouchers?|apple pay|google pay");
    private static final String COUPON_REGEX = "coupons?|promo codes?";
    private static final String CASH_ON_DELIVERY_TERMS = "cod|cash on delivery";
    public static final Pattern COD_TERMS = wholeWord(CASH_ON_DELIVERY_TERMS + "|pay on delivery");
    private static final String EMI_REGEX = "emi";
    public static final Pattern PAYMENT_TERMS = wholeWord("payment methods?|payment options?|how (can|do) i pay|upi|credit cards?|debit cards?|net banking");
    public static final Pattern DELIVERY_TERMS = wholeWord("delivery|deliver|arrive|arrival|shipping");
    public static final Pattern AFTER_DISPATCH_TERMS = wholeWord("after dispatch|already (shipped|dispatched)|once dispatched");
    public static final Pattern BEFORE_DISPATCH_TERMS = wholeWord("before dispatch|not (yet )?(shipped|dispatched)");
    public static final Pattern PERSONAL_REQUEST_TERMS = wholeWord("my");
    public static final Pattern ACTIVE_COUPON_TERMS = wholeWord("give me|active|today|any (codes?|coupons?)|what (is|s) (the|a|your) (coupon|promo) code");
    public static final Pattern SALE_ITEM_TERMS = wholeWord("sale|discounted|marked down");
    public static final Pattern COD_ELIGIBILITY_TERMS = wholeWord("my pincode|for my order|in my area|pin ?code [0-9]+");
    private static final String RETURN_ITEM_TERMS = "returns?|returning";
    public static final Pattern RETURN_TERMS = wholeWord(RETURN_ITEM_TERMS + "|" + REFUND_REGEX);
    private static final String EXCHANGE_REGEX = "exchang(e|es|ing)|swap";
    private static final String RETURN_OR_EXCHANGE_REGEX = RETURN_ITEM_TERMS + "|" + EXCHANGE_REGEX + "|" + REFUND_REGEX;
    public static final Pattern UNSUPPORTED_RETURN_TERMS = wholeWord("store credit|gift cards?|in store|at the store|to the store");
    public static final Pattern UNSUPPORTED_EXCHANGE_TERMS = wholeWord("colou?rs?|different (item|product|style)|another (item|product|style)");
    private static final String PICKUP_REGEX = "pick ?up";
    public static final Pattern PICKUP_TIMELINE_TERMS = wholeWord("when|how long|how soon|how many days|schedul(e|ed|ing)");
    public static final Pattern RETURN_COST_TERMS = wholeWord("cost|fee|fees|free|charges?|shipping|" + PICKUP_REGEX);
    public static final Pattern START_RETURN_TERMS = wholeWord("how (do|can|should) i|where (do|can) i|start|request|initiate");
    public static final Pattern EXPRESS_DELIVERY_TERMS = wholeWord("express");
    public static final Pattern DELIVERY_COST_TERMS = wholeWord("free|charges?|cost|fees?|how much|price");
    public static final Pattern DELAY_TERMS = wholeWord("delays?|delayed|late|hasn?t arrived");
    public static final Pattern DELIVERY_TIMELINE_TERMS = wholeWord("when|how long|how soon|times?|days|timelines?");
    public static final Pattern SHIRT_TERMS = wholeWord("shirts?");
    public static final Pattern TROUSER_TERMS = wholeWord("trousers?");
    public static final Pattern KURTA_OR_DRESS_TERMS = wholeWord("kurtas?|dress(es)?");

    public static final Pattern HELP_INTENT_TERMS = wholeWord(RETURN_OR_EXCHANGE_REGEX + "|deliver(y|ed)?|shipping|ship|"
            + "pay(ment|ments)?|accept|" + CASH_ON_DELIVERY_TERMS + "|" + EMI_REGEX + "|upi|" + CANCELLATION_REGEX
            + "|" + DAMAGED_REGEX + "|" + COUPON_REGEX + "|" + SIZE_GUIDE_REGEX
            + "|telephone number|support|contact|complaint|phone number|customer service|"
            + ORDER_STATUS_REGEX + "|order arriv(e|ed)");

    public static final Pattern REFUND_TERMS = wholeWord(REFUND_REGEX);
    public static final Pattern ORDER_STATUS_TERMS = wholeWord(ORDER_STATUS_REGEX);
    public static final Pattern SIZE_GUIDE_TERMS = wholeWord(SIZE_GUIDE_REGEX);
    public static final Pattern CANCELLATION_TERMS = wholeWord(CANCELLATION_REGEX);
    public static final Pattern DAMAGED_TERMS = wholeWord(DAMAGED_REGEX);
    public static final Pattern COUPON_TERMS = wholeWord(COUPON_REGEX);
    public static final Pattern EMI_TERMS = wholeWord(EMI_REGEX);
    public static final Pattern EXCHANGE_TERMS = wholeWord(EXCHANGE_REGEX);
    public static final Pattern RETURN_OR_EXCHANGE_TERMS = wholeWord(RETURN_OR_EXCHANGE_REGEX);
    public static final Pattern PICKUP_TERMS = wholeWord(PICKUP_REGEX);

    private static Pattern wholeWord(String regex) {
        return Pattern.compile(WHOLE_WORD_PREFIX_REGEX + regex + WHOLE_WORD_SUFFIX_REGEX);
    }

    private HelpQueryConstants() {
    }
}
