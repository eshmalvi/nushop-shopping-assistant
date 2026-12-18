package com.nushop.assistant.help;

import static com.nushop.assistant.constants.HelpConstants.ACCEPTED_PAYMENTS;
import static com.nushop.assistant.constants.HelpConstants.AFTER_DISPATCH;
import static com.nushop.assistant.constants.HelpConstants.AFTER_ITEM_RECEIVED;
import static com.nushop.assistant.constants.HelpConstants.BEFORE_DISPATCH;
import static com.nushop.assistant.constants.HelpConstants.BOLD_MARKER;
import static com.nushop.assistant.constants.HelpConstants.CANCELLATION_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.CITATION_FORMAT;
import static com.nushop.assistant.constants.HelpConstants.COD_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.COD_ELIGIBILITY_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.COMPLAINT_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.CONTACT_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.COUPON_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.DAMAGED_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.DELAYS;
import static com.nushop.assistant.constants.HelpConstants.DELIVERY_CHARGES_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.DELIVERY_STATUS_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.DELIVERY_TIMELINES_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.EMI_SECTION;
import static com.nushop.assistant.constants.HelpConstants.EXCHANGE_SIZE;
import static com.nushop.assistant.constants.HelpConstants.EXPRESS_DELIVERY;
import static com.nushop.assistant.constants.HelpConstants.FREE_DELIVERY;
import static com.nushop.assistant.constants.HelpConstants.HOW_TO_START;
import static com.nushop.assistant.constants.HelpConstants.LATE_ORDER_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.MENS_SHIRTS;
import static com.nushop.assistant.constants.HelpConstants.MENS_TROUSERS;
import static com.nushop.assistant.constants.HelpConstants.MONEY_REACHES_YOU;
import static com.nushop.assistant.constants.HelpConstants.ORDER_STATUS_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.PAYMENT_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.PHONE_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.PICKUP_STATUS_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.REFUND_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.REFUND_STATUS_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.RETURNS_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.RETURN_REFUND;
import static com.nushop.assistant.constants.HelpConstants.SALE_ITEMS;
import static com.nushop.assistant.constants.HelpConstants.SIZE_GUIDE_ARTICLE;
import static com.nushop.assistant.constants.HelpConstants.STANDARD_DELIVERY;
import static com.nushop.assistant.constants.HelpConstants.UNKNOWN_MESSAGE;
import static com.nushop.assistant.constants.HelpConstants.USING_COUPON;
import static com.nushop.assistant.constants.HelpConstants.WHAT_HAPPENS_NEXT;
import static com.nushop.assistant.constants.HelpConstants.WHAT_TO_DO;
import static com.nushop.assistant.constants.HelpConstants.WOMENS_KURTAS_DRESSES;
import static com.nushop.assistant.constants.HelpQueryConstants.ACTIVE_COUPON_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.AFTER_DISPATCH_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.BEFORE_DISPATCH_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.CANCELLATION_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.COD_ELIGIBILITY_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.COD_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.COMPLAINT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.CONTACT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.COUPON_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.DAMAGED_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.DELAY_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.DELIVERY_COST_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.DELIVERY_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.DELIVERY_TIMELINE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.EMI_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.EXCHANGE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.EXPRESS_DELIVERY_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.HELP_INTENT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.KURTA_OR_DRESS_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.ORDER_STATUS_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.PAYMENT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.PERSONAL_REQUEST_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.PHONE_NUMBER_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.PICKUP_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.PICKUP_TIMELINE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.REFUND_STATUS_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.REFUND_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.REFUND_TIMELINE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.RETURN_COST_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.RETURN_OR_EXCHANGE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.RETURN_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.SALE_ITEM_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.SHIPPING_DESTINATION_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.SHIRT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.SIZE_GUIDE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.START_RETURN_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.TROUSER_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.UNSUPPORTED_EXCHANGE_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.UNSUPPORTED_PAYMENT_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.UNSUPPORTED_RETURN_TERMS;
import static com.nushop.assistant.constants.HelpQueryConstants.WHOLE_WORD_PREFIX_REGEX;
import static com.nushop.assistant.constants.HelpQueryConstants.WHOLE_WORD_SUFFIX_REGEX;
import static com.nushop.assistant.constants.TextConstants.APOSTROPHES_REGEX;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.PARAGRAPH_BREAK;
import static com.nushop.assistant.constants.TextConstants.SPACE;
import static com.nushop.assistant.constants.TextConstants.WHITESPACE_REGEX;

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
        return has(text, HELP_INTENT_TERMS);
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
        if (has(text, REFUND_TERMS) && has(text, REFUND_STATUS_TERMS)) return HelpTopic.UNKNOWN;
        if (has(text, ORDER_STATUS_TERMS)) return HelpTopic.ORDER_STATUS;
        if (has(text, SHIPPING_DESTINATION_TERMS)) return HelpTopic.UNKNOWN;
        if (has(text, COMPLAINT_TERMS)) return HelpTopic.COMPLAINT;
        if (has(text, PHONE_NUMBER_TERMS)) return HelpTopic.PHONE_NUMBER;
        if (has(text, CONTACT_TERMS)) return HelpTopic.CONTACT;
        if (has(text, SIZE_GUIDE_TERMS)) return HelpTopic.SIZE_GUIDE;
        if (has(text, CANCELLATION_TERMS)) return HelpTopic.CANCELLATION;
        if (has(text, DAMAGED_TERMS)) return HelpTopic.DAMAGED;
        if (has(text, REFUND_TERMS) && has(text, REFUND_TIMELINE_TERMS)) return HelpTopic.REFUND_TIMELINE;
        if (has(text, RETURN_OR_EXCHANGE_TERMS)) return HelpTopic.RETURNS;
        if (has(text, UNSUPPORTED_PAYMENT_TERMS)) return HelpTopic.UNKNOWN;
        if (has(text, COUPON_TERMS)) return HelpTopic.COUPON;
        if (has(text, COD_TERMS)) return HelpTopic.COD;
        if (has(text, EMI_TERMS)) return HelpTopic.EMI;
        if (has(text, PAYMENT_TERMS)) return HelpTopic.PAYMENT;
        if (has(text, DELIVERY_TERMS)) return HelpTopic.DELIVERY;
        return HelpTopic.UNKNOWN;
    }

    private String cancellation(String text) {
        if (has(text, AFTER_DISPATCH_TERMS)) {
            return cite(CANCELLATION_ARTICLE, AFTER_DISPATCH);
        }
        if (has(text, BEFORE_DISPATCH_TERMS)) {
            return cite(CANCELLATION_ARTICLE, BEFORE_DISPATCH);
        }
        return cite(CANCELLATION_ARTICLE, BEFORE_DISPATCH, AFTER_DISPATCH);
    }

    private String refundTimeline(String text) {
        String policy = cite(REFUND_ARTICLE, AFTER_ITEM_RECEIVED, MONEY_REACHES_YOU);
        return has(text, PERSONAL_REQUEST_TERMS) ? REFUND_STATUS_MESSAGE + policy : policy;
    }

    private String coupon(String text) {
        if (has(text, ACTIVE_COUPON_TERMS)) {
            return unknown();
        }
        if (has(text, SALE_ITEM_TERMS)) return cite(COUPON_ARTICLE, SALE_ITEMS);
        return cite(COUPON_ARTICLE, USING_COUPON);
    }

    private String cashOnDelivery(String text) {
        String policy = cite(COD_ARTICLE);
        return has(text, COD_ELIGIBILITY_TERMS)
                ? COD_ELIGIBILITY_MESSAGE + policy : policy;
    }

    private enum HelpTopic {
        UNKNOWN, ORDER_STATUS, COMPLAINT, PHONE_NUMBER, CONTACT, SIZE_GUIDE, CANCELLATION,
        DAMAGED, REFUND_TIMELINE, RETURNS, COUPON, COD, EMI, PAYMENT, DELIVERY
    }

    private String returnsAndExchanges(String text) {
        boolean returns = has(text, RETURN_TERMS);
        boolean exchange = has(text, EXCHANGE_TERMS);
        if (has(text, UNSUPPORTED_RETURN_TERMS)) return unknown();
        if (exchange && has(text, UNSUPPORTED_EXCHANGE_TERMS)) {
            return unknown();
        }
        if (has(text, PICKUP_TERMS) && has(text, PICKUP_TIMELINE_TERMS)) {
            String policy = cite(RETURNS_ARTICLE, HOW_TO_START);
            return has(text, PERSONAL_REQUEST_TERMS) ? PICKUP_STATUS_MESSAGE + policy : policy;
        }
        if (has(text, RETURN_COST_TERMS)) {
            if (returns) return unknown();
            return cite(RETURNS_ARTICLE, EXCHANGE_SIZE);
        }
        if (has(text, START_RETURN_TERMS)) {
            return cite(RETURNS_ARTICLE, HOW_TO_START);
        }
        if (returns && exchange) return cite(RETURNS_ARTICLE, RETURN_REFUND, EXCHANGE_SIZE);
        if (exchange) return cite(RETURNS_ARTICLE, EXCHANGE_SIZE);
        return cite(RETURNS_ARTICLE, RETURN_REFUND);
    }

    private String delivery(String text) {
        boolean express = has(text, EXPRESS_DELIVERY_TERMS);
        if (has(text, DELIVERY_COST_TERMS)) {
            return cite(DELIVERY_CHARGES_ARTICLE, express ? EXPRESS_DELIVERY : FREE_DELIVERY);
        }
        if (has(text, DELAY_TERMS)) {
            return LATE_ORDER_MESSAGE + cite(DELIVERY_TIMELINES_ARTICLE, DELAYS);
        }
        if (!express && has(text, DELIVERY_TIMELINE_TERMS)) {
            String policy = cite(DELIVERY_TIMELINES_ARTICLE, STANDARD_DELIVERY);
            if (has(text, PERSONAL_REQUEST_TERMS)) return DELIVERY_STATUS_MESSAGE + policy;
            return policy;
        }
        return unknown();
    }

    private String sizeGuide(String text) {
        if (has(text, SHIRT_TERMS)) return cite(SIZE_GUIDE_ARTICLE, MENS_SHIRTS);
        if (has(text, TROUSER_TERMS)) return cite(SIZE_GUIDE_ARTICLE, MENS_TROUSERS);
        if (has(text, KURTA_OR_DRESS_TERMS)) return cite(SIZE_GUIDE_ARTICLE, WOMENS_KURTAS_DRESSES);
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
        return answers.isEmpty() ? unknown() : String.join(PARAGRAPH_BREAK, answers);
    }

    private String format(HelpSection section) {
        return section.text().replace(BOLD_MARKER, EMPTY_TEXT).trim()
                + CITATION_FORMAT.formatted(section.title(), section.section(), section.version(), section.url());
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll(APOSTROPHES_REGEX, EMPTY_TEXT).replaceAll(WHITESPACE_REGEX, SPACE).trim();
    }

    private boolean has(String text, String words) {
        return Pattern.compile(WHOLE_WORD_PREFIX_REGEX + words + WHOLE_WORD_SUFFIX_REGEX).matcher(text).find();
    }

    private String unknown() {
        return UNKNOWN_MESSAGE;
    }
}
