package com.nushop.assistant.help;

import static com.nushop.assistant.help.HelpConstants.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class HelpService {
    private final List<HelpSection> sections;

    public HelpService(HelpArticleLoader articleLoader) throws IOException {
        sections = List.copyOf(articleLoader.loadSections());
    }

    public boolean handles(String message) {
        String text = normalize(message);
        return has(text, "returns?|returning|exchang(e|es|ing)|swap|refunds?|deliver(y|ed)?|shipping|ship|"
                + "pay(ment|ments)?|accept|cod|cash on delivery|emi|upi|cancel(l?ing|l?ed|lation)?|"
                + "damaged|wrong item|coupons?|promo codes?|size (guide|chart)|telephone number|"
                + "support|contact|complaint|phone number|customer service|track(ing)?|order status|"
                + "where (is|s) my order|has my order (shipped|dispatched)|order arriv(e|ed)");
    }

    public String answer(String message) {
        String text = normalize(message);
        return switch (topic(text)) {
            case UNKNOWN -> unknown();
            case ORDER_STATUS -> ORDER_STATUS_MESSAGE;
            case COMPLAINT -> COMPLAINT_MESSAGE + cite(CONTACT_ARTICLE);
            case PHONE_NUMBER -> PHONE_MESSAGE + cite(CONTACT_ARTICLE);
            case CONTACT -> cite(CONTACT_ARTICLE);
            case SIZE_GUIDE -> sizeGuide(text);
            case CANCELLATION -> cancellation(text);
            case DAMAGED -> cite(DAMAGED_ARTICLE, WHAT_TO_DO, WHAT_HAPPENS_NEXT);
            case REFUND_TIMELINE -> refundTimeline(text);
            case RETURNS -> returnsAndExchanges(text);
            case COUPON -> coupon(text);
            case COD -> cashOnDelivery(text);
            case EMI -> cite(PAYMENT_ARTICLE, EMI_SECTION);
            case PAYMENT -> cite(PAYMENT_ARTICLE, ACCEPTED_PAYMENTS);
            case DELIVERY -> delivery(text);
        };
    }

    private HelpTopic topic(String text) {
        if (has(text, "refunds?") && has(text, "track(ing)?|status|did .* go through")) return HelpTopic.UNKNOWN;
        if (has(text, "track(ing)?|order status|where (is|s) my order|has my order (shipped|dispatched)")) return HelpTopic.ORDER_STATUS;
        if (has(text, "ship(ping)? to|deliver(y)? to|international|overseas|abroad|nepal")) return HelpTopic.UNKNOWN;
        if (has(text, "rude|complaint|complain")) return HelpTopic.COMPLAINT;
        if (has(text, "phone number|telephone number")) return HelpTopic.PHONE_NUMBER;
        if (has(text, "contact|support|customer service")) return HelpTopic.CONTACT;
        if (has(text, "size (guide|chart)")) return HelpTopic.SIZE_GUIDE;
        if (has(text, "cancel(l?ing|l?ed|lation)?")) return HelpTopic.CANCELLATION;
        if (has(text, "damaged|wrong item")) return HelpTopic.DAMAGED;
        if (has(text, "refunds?") && has(text, "when|how long|time|days|reach|receive|card|bank account")) return HelpTopic.REFUND_TIMELINE;
        if (has(text, "returns?|returning|exchang(e|es|ing)|swap|refunds?")) return HelpTopic.RETURNS;
        if (has(text, "gift cards?|paypal|wallets?|bnpl|vouchers?|apple pay|google pay")) return HelpTopic.UNKNOWN;
        if (has(text, "coupons?|promo codes?")) return HelpTopic.COUPON;
        if (has(text, "cod|cash on delivery|pay on delivery")) return HelpTopic.COD;
        if (has(text, "emi")) return HelpTopic.EMI;
        if (has(text, "payment methods?|payment options?|how (can|do) i pay|upi|credit cards?|debit cards?|net banking")) return HelpTopic.PAYMENT;
        if (has(text, "delivery|deliver|arrive|arrival|shipping")) return HelpTopic.DELIVERY;
        return HelpTopic.UNKNOWN;
    }

    private String cancellation(String text) {
        if (has(text, "after dispatch|already (shipped|dispatched)|once dispatched")) {
            return cite(CANCELLATION_ARTICLE, AFTER_DISPATCH);
        }
        if (has(text, "before dispatch|not (yet )?(shipped|dispatched)")) {
            return cite(CANCELLATION_ARTICLE, BEFORE_DISPATCH);
        }
        return cite(CANCELLATION_ARTICLE, BEFORE_DISPATCH, AFTER_DISPATCH);
    }

    private String refundTimeline(String text) {
        String policy = cite(REFUND_ARTICLE, AFTER_ITEM_RECEIVED, MONEY_REACHES_YOU);
        return has(text, "my") ? REFUND_STATUS_MESSAGE + policy : policy;
    }

    private String coupon(String text) {
        if (has(text, "give me|active|today|any (codes?|coupons?)|what (is|s) (the|a|your) (coupon|promo) code")) {
            return unknown();
        }
        if (has(text, "sale|discounted|marked down")) return cite(COUPON_ARTICLE, SALE_ITEMS);
        return cite(COUPON_ARTICLE, USING_COUPON);
    }

    private String cashOnDelivery(String text) {
        String policy = cite(COD_ARTICLE);
        return has(text, "my pincode|for my order|in my area|pin ?code [0-9]+")
                ? COD_ELIGIBILITY_MESSAGE + policy : policy;
    }

    private enum HelpTopic {
        UNKNOWN, ORDER_STATUS, COMPLAINT, PHONE_NUMBER, CONTACT, SIZE_GUIDE, CANCELLATION,
        DAMAGED, REFUND_TIMELINE, RETURNS, COUPON, COD, EMI, PAYMENT, DELIVERY
    }

    private String returnsAndExchanges(String text) {
        boolean returns = has(text, "returns?|returning|refunds?");
        boolean exchange = has(text, "exchang(e|es|ing)|swap");
        if (has(text, "store credit|gift cards?|in store|at the store|to the store")) return unknown();
        if (exchange && has(text, "colou?rs?|different (item|product|style)|another (item|product|style)")) {
            return unknown();
        }
        if (has(text, "pick ?up") && has(text, "when|how long|how soon|how many days|schedul(e|ed|ing)")) {
            String policy = cite(RETURNS_ARTICLE, HOW_TO_START);
            return has(text, "my") ? PICKUP_STATUS_MESSAGE + policy : policy;
        }
        if (has(text, "cost|fee|fees|free|charges?|shipping|pick ?up")) {
            if (returns) return unknown();
            return cite(RETURNS_ARTICLE, EXCHANGE_SIZE);
        }
        if (has(text, "how (do|can|should) i|where (do|can) i|start|request|initiate")) {
            return cite(RETURNS_ARTICLE, HOW_TO_START);
        }
        if (returns && exchange) return cite(RETURNS_ARTICLE, RETURN_REFUND, EXCHANGE_SIZE);
        if (exchange) return cite(RETURNS_ARTICLE, EXCHANGE_SIZE);
        return cite(RETURNS_ARTICLE, RETURN_REFUND);
    }

    private String delivery(String text) {
        boolean express = has(text, "express");
        if (has(text, "free|charges?|cost|fees?|how much|price")) {
            return cite(DELIVERY_CHARGES_ARTICLE, express ? EXPRESS_DELIVERY : FREE_DELIVERY);
        }
        if (has(text, "delays?|delayed|late|hasn?t arrived")) {
            return LATE_ORDER_MESSAGE + cite(DELIVERY_TIMELINES_ARTICLE, DELAYS);
        }
        if (!express && has(text, "when|how long|how soon|times?|days|timelines?")) {
            String policy = cite(DELIVERY_TIMELINES_ARTICLE, STANDARD_DELIVERY);
            if (has(text, "my")) return DELIVERY_STATUS_MESSAGE + policy;
            return policy;
        }
        return unknown();
    }

    private String sizeGuide(String text) {
        if (has(text, "shirts?")) return cite(SIZE_GUIDE_ARTICLE, MENS_SHIRTS);
        if (has(text, "trousers?")) return cite(SIZE_GUIDE_ARTICLE, MENS_TROUSERS);
        if (has(text, "kurtas?|dress(es)?")) return cite(SIZE_GUIDE_ARTICLE, WOMENS_KURTAS_DRESSES);
        return cite(SIZE_GUIDE_ARTICLE, MENS_SHIRTS, MENS_TROUSERS, WOMENS_KURTAS_DRESSES);
    }

    private String cite(String article, String... headings) {
        List<String> answers = new ArrayList<>();
        if (headings.length == 0) {
            for (HelpSection section : sections) {
                if (section.articleId().equals(article)) answers.add(format(section));
            }
        } else {
            for (String heading : headings) {
                for (HelpSection section : sections) {
                    if (section.articleId().equals(article) && section.section().equals(heading)) answers.add(format(section));
                }
            }
            if (answers.size() != headings.length) return unknown();
        }
        return answers.isEmpty() ? unknown() : String.join("\n\n", answers);
    }

    private String format(HelpSection section) {
        return section.text().replace("**", "").trim() + "\nSource: " + section.title() + " | "
                + section.section() + " | version " + section.version() + " | " + section.url();
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[’']", "").replaceAll("\\s+", " ").trim();
    }

    private boolean has(String text, String words) {
        return Pattern.compile("\\b(?:" + words + ")\\b").matcher(text).find();
    }

    private String unknown() {
        return UNKNOWN_MESSAGE;
    }
}
