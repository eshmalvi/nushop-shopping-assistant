package com.nushop.assistant;

import static org.junit.jupiter.api.Assertions.*;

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
        assertTrue(assistant.answer("where is my order").contains("don't know"));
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
        assertTrue(assistant.answer("how much does it cost to return an item").contains("cannot confirm"));
        assertTrue(assistant.answer("can I return a worn shirt").contains("unworn"));
        assertTrue(assistant.answer("do you accept paypal").contains("cannot confirm"));
        assertTrue(assistant.answer("is return free").contains("cannot confirm"));
        assertTrue(assistant.answer("do you accept gift cards").contains("cannot confirm"));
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
        assertFalse(assistant.answer("I want to order a navy shirt in L").contains("help articles"));
    }
}
