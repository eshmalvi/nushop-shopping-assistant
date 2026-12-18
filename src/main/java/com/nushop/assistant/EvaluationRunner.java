package com.nushop.assistant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class EvaluationRunner implements ApplicationRunner {
    private final ShoppingAssistant assistant;
    private final ObjectMapper objectMapper;

    public EvaluationRunner(ShoppingAssistant assistant, ObjectMapper objectMapper) {
        this.assistant = assistant;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!args.containsOption("eval")) return;
        JsonNode catalog;
        try (InputStream input = getClass().getResourceAsStream("/data/catalog.json")) {
            catalog = objectMapper.readTree(input);
        }
        int queryCount = 0;
        int expectedCount = 0;
        int wrongMatches = 0;
        int missedMatches = 0;
        int falseEmpty = 0;
        int falseNonEmpty = 0;
        int refusals = 0;
        List<String> errors = new ArrayList<>();
        String[] colors = {"Navy", "White", "Maroon", "Black", "Beige"};
        String[] sizes = {"S", "M", "L", "XL"};
        int[] limits = {1000, 1500, 2500};
        for (String color : colors) {
            for (String size : sizes) {
                for (int limit : limits) {
                    String message = color.toLowerCase() + " shirt in " + size + " under " + limit;
                    Set<String> expected = expectedShirts(catalog, color, size, limit);
                    String answer = assistant.answer(message);
                    Set<String> actual = parseVariants(answer);
                    Set<String> wrong = new HashSet<>(actual);
                    wrong.removeAll(expected);
                    Set<String> missed = new HashSet<>(expected);
                    missed.removeAll(actual);
                    wrongMatches += wrong.size();
                    missedMatches += missed.size();
                    expectedCount += expected.size();
                    if (!expected.isEmpty() && answer.startsWith("No in-stock")) falseEmpty++;
                    if (expected.isEmpty() && !actual.isEmpty()) falseNonEmpty++;
                    if (answer.startsWith("I cannot") || answer.startsWith("Please")) refusals++;
                    if (!wrong.isEmpty() || !missed.isEmpty() || answer.startsWith("I cannot")) {
                        errors.add(message + " | wrong=" + wrong.size() + " missed=" + missed.size());
                    }
                    queryCount++;
                }
            }
        }
        System.out.println("Generated product queries: " + queryCount);
        System.out.println("Expected matching variant occurrences: " + expectedCount);
        System.out.println("Wrong returned variant occurrences: " + wrongMatches);
        System.out.println("Missed variant occurrences: " + missedMatches);
        System.out.println("Incorrect no-match replies: " + falseEmpty);
        System.out.println("Non-empty replies where none qualify: " + falseNonEmpty);
        System.out.println("Parser refusals: " + refusals);
        for (String error : errors) System.out.println("  " + error);
        String[][] cases = {
                {"how long do I have to return something", "10 days", "#returning-for-a-refund"},
                {"do you exchange sizes", "7 days", "#exchanging-for-a-different-size"},
                {"is delivery free", "999", "#when-delivery-is-free"},
                {"can I pay cash on delivery", "5,000", "https://nushop.in/help/cod"}
        };
        int helpCorrect = 0;
        for (String[] helpCase : cases) {
            String answer = assistant.answer(helpCase[0]);
            if (answer.contains(helpCase[1]) && answer.contains(helpCase[2])) helpCorrect++;
        }
        int abstentions = 0;
        for (String message : new String[]{"where is my order", "do you ship to Nepal"}) {
            if (assistant.answer(message).contains("don't know")) abstentions++;
        }
        System.out.println("Help answer and citation checks: " + helpCorrect + "/" + cases.length);
        System.out.println("Unsupported help abstentions: " + abstentions + "/2");
    }

    private Set<String> expectedShirts(JsonNode catalog, String color, String size, int limit) {
        Set<String> expected = new HashSet<>();
        for (JsonNode product : catalog) {
            boolean shirt = false;
            for (JsonNode category : product.path("category_path")) {
                if (category.asText().equalsIgnoreCase("shirts")) shirt = true;
            }
            String title = product.path("title").asText();
            if (title.toLowerCase().matches(".*\\bshirts?\\b.*")) shirt = true;
            if (!shirt) continue;
            String[] parts = title.split(" - ");
            for (JsonNode variant : product.path("variants")) {
                JsonNode options = variant.path("options");
                String actualColor = options.path("color").asText("");
                String actualSize = options.path("size").asText("");
                if (parts.length == 3) {
                    if (actualColor.isEmpty()) actualColor = parts[1];
                    if (actualSize.isEmpty()) actualSize = parts[2];
                }
                if (actualColor.equalsIgnoreCase(color) && actualSize.equalsIgnoreCase(size)
                        && variant.path("price").asInt() < limit && variant.path("stock").asInt() > 0) {
                    expected.add(product.path("product_id").asText() + "|" + variant.path("sku").asText());
                }
            }
        }
        return expected;
    }

    private Set<String> parseVariants(String answer) {
        Set<String> result = new HashSet<>();
        for (String line : answer.split("\\R")) {
            String[] parts = line.split("\\s*\\|\\s*");
            if (parts.length >= 3 && parts[0].startsWith("P-")) {
                result.add(parts[0].trim() + "|" + parts[1].trim());
            }
        }
        return result;
    }
}
