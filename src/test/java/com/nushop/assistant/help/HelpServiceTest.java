package com.nushop.assistant.help;

import static com.nushop.assistant.constants.AssistantTestConstants.COTTON_KURTA_QUERY;
import static com.nushop.assistant.constants.AssistantTestConstants.FREE_DELIVERY_QUERY;
import static com.nushop.assistant.constants.AssistantTestConstants.LEGACY_KURTA_SKU;
import static com.nushop.assistant.constants.AssistantTestConstants.NAVY_SHIRT_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.BEFORE_DISPATCH_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.BHUTAN_SHIPPING_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CANCEL_AFTER_DISPATCH_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CANCEL_ORDER_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CANNOT_CANCEL;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CASH_ON_DELIVERY_ANCHORED_URL_PREFIX;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CASH_ON_DELIVERY_LIMIT;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CASH_ON_DELIVERY_PATH;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CASH_ON_DELIVERY_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CASH_ON_DELIVERY_URL;
import static com.nushop.assistant.constants.HelpServiceTestConstants.COLOR_EXCHANGE_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CONTACT_SUPPORT_PATH;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CONTACT_SUPPORT_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.COUPON_CHECKOUT;
import static com.nushop.assistant.constants.HelpServiceTestConstants.COUPON_CHECKOUT_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.CURRENT_RETURN_WINDOW;
import static com.nushop.assistant.constants.HelpServiceTestConstants.DAMAGED_ITEM_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.DAMAGED_ITEM_SECTION;
import static com.nushop.assistant.constants.HelpServiceTestConstants.EMI_SECTION_PATH;
import static com.nushop.assistant.constants.HelpServiceTestConstants.EXPRESS_COST_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.EXPRESS_FEE;
import static com.nushop.assistant.constants.HelpServiceTestConstants.EXPRESS_TIMELINE_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.FREE_DELIVERY_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.FREE_DELIVERY_THRESHOLD;
import static com.nushop.assistant.constants.HelpServiceTestConstants.FREE_RETURN_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.GENERAL_DELIVERY_TIMELINES;
import static com.nushop.assistant.constants.HelpServiceTestConstants.GIFT_CARD_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.MY_REFUND_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NEPAL_SHIPPING_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_COST_EMI_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_LIVE_COMPLAINT_INVESTIGATION;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_LIVE_ELIGIBILITY_CHECK;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_LIVE_ORDER_STATUS;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_LIVE_PICKUP_STATUS;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_LIVE_REFUND_STATUS;
import static com.nushop.assistant.constants.HelpServiceTestConstants.NO_PUBLISHED_PHONE_NUMBER;
import static com.nushop.assistant.constants.HelpServiceTestConstants.OBSOLETE_RETURN_WINDOW;
import static com.nushop.assistant.constants.HelpServiceTestConstants.ORDER_ARRIVAL_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.ORDER_SHIPPED_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.ORDER_STATUS_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PAYPAL_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PAY_ON_DELIVERY_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PHONE_NUMBER_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PICKUP_WINDOW;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PINCODE_COD_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.PRODUCT_NO_MATCH;
import static com.nushop.assistant.constants.HelpServiceTestConstants.REFUND_STATUS_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.REFUND_TIMELINE_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_COST_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_PICKUP_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_SECTION;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_SECTION_URL;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_SECTION_VERSION;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_WINDOW_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RETURN_WINDOW_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.RUDE_DELIVERY_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SHIRT_SIZE_CHART_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SHIRT_SIZE_CHART_SECTION;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SINGLE_COUPON_RULE;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SIZE_EXCHANGE_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SIZE_EXCHANGE_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.SIZE_EXCHANGE_WINDOW;
import static com.nushop.assistant.constants.HelpServiceTestConstants.STACK_COUPON_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.STANDARD_DELIVERY_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.START_RETURN_ANCHOR;
import static com.nushop.assistant.constants.HelpServiceTestConstants.START_RETURN_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.STORE_CREDIT_QUERY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.UNKNOWN_ORDER_STATUS;
import static com.nushop.assistant.constants.HelpServiceTestConstants.UNKNOWN_POLICY;
import static com.nushop.assistant.constants.HelpServiceTestConstants.UNWORN_REQUIREMENT;
import static com.nushop.assistant.constants.HelpServiceTestConstants.WORN_RETURN_QUERY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nushop.assistant.ShoppingAssistant;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HelpServiceTest {
    @Autowired ShoppingAssistant assistant;

    @Test
    void sharedPatternsAndCatalogRemainStableAcrossParallelRequests() {
        List<String> messages = List.of(NAVY_SHIRT_QUERY, COTTON_KURTA_QUERY, RETURN_WINDOW_QUERY,
                FREE_DELIVERY_QUERY, MY_REFUND_QUERY, COLOR_EXCHANGE_QUERY, REFUND_STATUS_QUERY);
        List<String> answers = messages.stream().map(assistant::answer).toList();
        List<String> explanations = messages.stream().map(assistant::explain).toList();

        IntStream.range(0, 140).parallel().forEach(index -> {
            int position = index % messages.size();
            assertEquals(answers.get(position), assistant.answer(messages.get(position)));
            assertEquals(explanations.get(position), assistant.explain(messages.get(position)));
        });
    }

    @Test
    void currentReturnPolicyHasSectionCitation() {
        String answer = assistant.answer(RETURN_WINDOW_QUERY);
        assertTrue(answer.contains(CURRENT_RETURN_WINDOW));
        assertFalse(answer.contains(OBSOLETE_RETURN_WINDOW));
        assertTrue(answer.contains(RETURN_SECTION));
        assertTrue(answer.contains(RETURN_SECTION_URL));
        assertTrue(answer.contains(RETURN_SECTION_VERSION));
    }

    @Test
    void exchangeAndDeliveryAnswersUseTheirOwnSections() {
        String exchange = assistant.answer(SIZE_EXCHANGE_QUERY);
        assertTrue(exchange.contains(SIZE_EXCHANGE_WINDOW));
        assertTrue(exchange.contains(SIZE_EXCHANGE_ANCHOR));
        String delivery = assistant.answer(FREE_DELIVERY_QUERY);
        assertTrue(delivery.contains(FREE_DELIVERY_THRESHOLD));
        assertTrue(delivery.contains(FREE_DELIVERY_ANCHOR));
    }

    @Test
    void orderStatusAndUnsupportedDestinationsDoNotGuess() {
        assertTrue(assistant.answer(ORDER_STATUS_QUERY).contains(UNKNOWN_ORDER_STATUS));
        assertTrue(assistant.answer(ORDER_SHIPPED_QUERY).contains(UNKNOWN_ORDER_STATUS));
        assertTrue(assistant.answer(NEPAL_SHIPPING_QUERY).contains(UNKNOWN_POLICY));
    }

    @Test
    void orderDeliveryTimingIsNotPresentedAsARealTimePromise() {
        String answer = assistant.answer(ORDER_ARRIVAL_QUERY);
        assertTrue(answer.contains(NO_LIVE_ORDER_STATUS));
        assertTrue(answer.contains(GENERAL_DELIVERY_TIMELINES));
        assertTrue(answer.contains(STANDARD_DELIVERY_ANCHOR));
    }

    @Test
    void specificQuestionsAreNotAnsweredAsIfTheDetailsWereKnown() {
        assertTrue(assistant.answer(RETURN_COST_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(WORN_RETURN_QUERY).contains(UNWORN_REQUIREMENT));
        assertTrue(assistant.answer(PAYPAL_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(FREE_RETURN_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(GIFT_CARD_QUERY).contains(UNKNOWN_POLICY));
    }

    @Test
    void sectionlessCodArticleLinksToTheArticle() {
        String answer = assistant.answer(CASH_ON_DELIVERY_QUERY);
        assertTrue(answer.contains(CASH_ON_DELIVERY_LIMIT));
        assertTrue(answer.contains(CASH_ON_DELIVERY_URL));
        assertFalse(answer.contains(CASH_ON_DELIVERY_ANCHORED_URL_PREFIX));
    }

    @Test
    void productSearchStillWorksThroughTheSameEntryPoint() {
        assertTrue(assistant.answer(NAVY_SHIRT_QUERY).contains(PRODUCT_NO_MATCH));
        assertTrue(assistant.answer(COTTON_KURTA_QUERY).contains(LEGACY_KURTA_SKU));
    }

    @Test
    void coversTheHelpArticlesMissingFromTheFirstVersion() {
        assertTrue(assistant.answer(CANCEL_ORDER_QUERY).contains(BEFORE_DISPATCH_ANCHOR));
        assertTrue(assistant.answer(CANCEL_AFTER_DISPATCH_QUERY).contains(CANNOT_CANCEL));
        assertTrue(assistant.answer(DAMAGED_ITEM_QUERY).contains(DAMAGED_ITEM_SECTION));
        assertTrue(assistant.answer(STACK_COUPON_QUERY).contains(SINGLE_COUPON_RULE));
        assertTrue(assistant.answer(SHIRT_SIZE_CHART_QUERY).contains(SHIRT_SIZE_CHART_SECTION));
        assertTrue(assistant.answer(CONTACT_SUPPORT_QUERY).contains(CONTACT_SUPPORT_PATH));
    }

    @Test
    void selectsTheSectionThatActuallyAnswersTheQuestion() {
        assertTrue(assistant.answer(START_RETURN_QUERY).contains(START_RETURN_ANCHOR));
        assertTrue(assistant.answer(EXPRESS_COST_QUERY).contains(EXPRESS_FEE));
        assertTrue(assistant.answer(PAY_ON_DELIVERY_QUERY).contains(CASH_ON_DELIVERY_PATH));
        assertTrue(assistant.answer(NO_COST_EMI_QUERY).contains(EMI_SECTION_PATH));
        String refund = assistant.answer(MY_REFUND_QUERY);
        assertTrue(refund.contains(NO_LIVE_REFUND_STATUS));
        assertTrue(refund.contains(REFUND_TIMELINE_ANCHOR));
        assertFalse(refund.contains(RETURN_WINDOW_ANCHOR));
    }

    @Test
    void distinguishesKnownHelpPolicyFromUnsupportedDetails() {
        String colorExchange = assistant.answer(COLOR_EXCHANGE_QUERY);
        assertTrue(colorExchange.contains(UNKNOWN_POLICY));
        assertFalse(colorExchange.contains(SIZE_EXCHANGE_WINDOW));
        String pickup = assistant.answer(RETURN_PICKUP_QUERY);
        assertTrue(pickup.contains(NO_LIVE_PICKUP_STATUS));
        assertTrue(pickup.contains(PICKUP_WINDOW));
        assertTrue(pickup.contains(START_RETURN_ANCHOR));
        assertTrue(assistant.answer(PHONE_NUMBER_QUERY).contains(NO_PUBLISHED_PHONE_NUMBER));
        assertTrue(assistant.answer(COUPON_CHECKOUT_QUERY).contains(COUPON_CHECKOUT));
    }

    @Test
    void doesNotApplyGeneralPolicyToUnknownDetails() {
        assertTrue(assistant.answer(BHUTAN_SHIPPING_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(EXPRESS_TIMELINE_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(PINCODE_COD_QUERY).contains(NO_LIVE_ELIGIBILITY_CHECK));
        assertTrue(assistant.answer(RUDE_DELIVERY_QUERY).contains(NO_LIVE_COMPLAINT_INVESTIGATION));
        assertTrue(assistant.answer(STORE_CREDIT_QUERY).contains(UNKNOWN_POLICY));
        assertTrue(assistant.answer(REFUND_STATUS_QUERY).contains(UNKNOWN_POLICY));
    }
}
