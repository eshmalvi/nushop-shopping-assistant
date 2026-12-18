package com.nushop.assistant.help;

import static org.junit.jupiter.api.Assertions.*;

import com.nushop.assistant.ShoppingAssistant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HelpServiceTest {
    @Autowired ShoppingAssistant assistant;

    @Test
    void currentReturnPolicyHasSectionCitation() {
        String answer = assistant.answer("how long do I have to return something");
        assertTrue(answer.contains("10 days"));
        assertFalse(answer.contains("14 days"));
        assertTrue(answer.contains("Returning for a refund"));
        assertTrue(answer.contains("https://nushop.in/help/returns-exchanges#returning-for-a-refund"));
        assertTrue(answer.contains("version 3"));
    }

    @Test
    void exchangeAndDeliveryAnswersUseTheirOwnSections() {
        String exchange = assistant.answer("do you exchange sizes");
        assertTrue(exchange.contains("7 days"));
        assertTrue(exchange.contains("#exchanging-for-a-different-size"));
        String delivery = assistant.answer("is delivery free");
        assertTrue(delivery.contains("999"));
        assertTrue(delivery.contains("#when-delivery-is-free"));
    }

    @Test
    void orderStatusAndUnsupportedDestinationsDoNotGuess() {
        assertTrue(assistant.answer("where is my order").contains("don't know your order status"));
        assertTrue(assistant.answer("has my order shipped").contains("don't know your order status"));
        assertTrue(assistant.answer("do you ship to Nepal").contains("don't know"));
    }

    @Test
    void orderDeliveryTimingIsNotPresentedAsARealTimePromise() {
        String answer = assistant.answer("when will my order arrive");
        assertTrue(answer.contains("cannot see your order status"));
        assertTrue(answer.contains("General delivery timelines"));
        assertTrue(answer.contains("#standard-delivery"));
    }

    @Test
    void specificQuestionsAreNotAnsweredAsIfTheDetailsWereKnown() {
        assertTrue(assistant.answer("how much does it cost to return an item").contains("don't know"));
        assertTrue(assistant.answer("can I return a worn shirt").contains("unworn"));
        assertTrue(assistant.answer("do you accept paypal").contains("don't know"));
        assertTrue(assistant.answer("is return free").contains("don't know"));
        assertTrue(assistant.answer("do you accept gift cards").contains("don't know"));
    }

    @Test
    void sectionlessCodArticleLinksToTheArticle() {
        String answer = assistant.answer("can I pay cash on delivery");
        assertTrue(answer.contains("5,000"));
        assertTrue(answer.contains("https://nushop.in/help/cod"));
        assertFalse(answer.contains("https://nushop.in/help/cod#"));
    }

    @Test
    void productSearchStillWorksThroughTheSameEntryPoint() {
        assertTrue(assistant.answer("navy shirt in L under 1500").contains("No in-stock"));
        assertTrue(assistant.answer("cotton kurta size L").contains("GEN-7714"));
    }

    @Test
    void coversTheHelpArticlesMissingFromTheFirstVersion() {
        assertTrue(assistant.answer("can I cancel my order").contains("#before-dispatch"));
        assertTrue(assistant.answer("can I cancel after dispatch").contains("cannot be cancelled"));
        assertTrue(assistant.answer("my shirt arrived damaged").contains("/damaged-item#what-to-do"));
        assertTrue(assistant.answer("can I stack coupon codes").contains("One coupon per order"));
        assertTrue(assistant.answer("mens shirt size chart").contains("/size-guide#mens-shirts"));
        assertTrue(assistant.answer("how do I contact support").contains("/help/contact"));
    }

    @Test
    void selectsTheSectionThatActuallyAnswersTheQuestion() {
        assertTrue(assistant.answer("how do I return my item").contains("#how-to-start-one"));
        assertTrue(assistant.answer("how much is express delivery").contains("Rs 149"));
        assertTrue(assistant.answer("can I pay on delivery").contains("/help/cod"));
        assertTrue(assistant.answer("is no-cost EMI available").contains("/payment-methods#emi"));
        String refund = assistant.answer("when will I get my refund for the return");
        assertTrue(refund.contains("cannot see your refund status"));
        assertTrue(refund.contains("#when-the-money-reaches-you"));
        assertFalse(refund.contains("#returning-for-a-refund"));
    }

    @Test
    void distinguishesKnownHelpPolicyFromUnsupportedDetails() {
        String colorExchange = assistant.answer("can I exchange for a different colour");
        assertTrue(colorExchange.contains("don't know"));
        assertFalse(colorExchange.contains("7 days"));
        String pickup = assistant.answer("when does my return pickup happen");
        assertTrue(pickup.contains("cannot see your pickup appointment"));
        assertTrue(pickup.contains("within two working days"));
        assertTrue(pickup.contains("#how-to-start-one"));
        assertTrue(assistant.answer("what is your phone number").contains("does not list a phone number"));
        assertTrue(assistant.answer("where do I enter a code for a coupon").contains("applied at checkout"));
    }

    @Test
    void doesNotApplyGeneralPolicyToUnknownDetails() {
        assertTrue(assistant.answer("do you ship to Bhutan").contains("don't know"));
        assertTrue(assistant.answer("how long does express delivery take").contains("don't know"));
        assertTrue(assistant.answer("is COD available for my pincode").contains("cannot check"));
        assertTrue(assistant.answer("the delivery person was rude").contains("cannot investigate"));
        assertTrue(assistant.answer("can I return my shirt for store credit").contains("don't know"));
        assertTrue(assistant.answer("did my refund go through").contains("don't know"));
    }
}
