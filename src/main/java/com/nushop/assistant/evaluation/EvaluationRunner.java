package com.nushop.assistant.evaluation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nushop.assistant.ShoppingAssistant;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class EvaluationRunner implements ApplicationRunner {
    private static final Pattern PURCHASE_FACTS = Pattern.compile(" \\| Rs (\\d+) \\| stock=(\\d+)$");
    private static final String HELP_URL = "https://nushop.in/help/";
    private final ShoppingAssistant assistant;
    private final ObjectMapper objectMapper;

    public EvaluationRunner(ShoppingAssistant assistant, ObjectMapper objectMapper) {
        this.assistant = assistant;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (args.containsOption("eval")) System.out.print(report());
    }

    String report() throws IOException {
        Map<String, CatalogOracle.Row> catalog = CatalogOracle.read(objectMapper);
        List<ProductCase> cases = productCases();
        ProductMetrics metrics = new ProductMetrics();
        for (ProductCase test : cases) evaluateProduct(test, catalog, metrics);
        return metrics.report(cases.size()) + evaluateHelp();
    }

    private List<ProductCase> productCases() {
        List<ProductCase> cases = new ArrayList<>();
        addClothingCases(cases, "shirt", "shirts", List.of("navy", "white", "maroon", "black", "beige"),
                List.of("s", "m", "l", "xl"), List.of(1000, 1500, 2500), false);
        addClothingCases(cases, "kurta", "kurtas", List.of("maroon", "off white", "teal"),
                List.of("s", "l", "xxl"), List.of(1349, 2100), true);
        addClothingCases(cases, "dress", "dresses", List.of("black", "blush", "ivory"),
                List.of("xs", "s", "m"), List.of(1550, 3000), true);
        for (String waist : List.of("28", "30", "32", "34", "36", "38")) {
            cases.add(new ProductCase("cheapest formal trousers in " + waist,
                    row -> matchesWaist(row, waist) && row.occasion().equals("formal"), true));
            cases.add(new ProductCase("show me trousers in " + waist + " below ₹2,100",
                    row -> matchesWaist(row, waist) && row.price() < 2100, false));
            for (String inseam : List.of("30", "32")) {
                cases.add(new ProductCase("trousers size " + waist + "x" + inseam + " between 1500 and 2500",
                        row -> matchesWaist(row, waist) && row.inseam().equals(inseam)
                                && row.price() >= 1500 && row.price() <= 2500, false));
            }
        }
        cases.add(new ProductCase("cotton kurta size L", row -> row.category().equals("kurtas")
                && row.size().equals("l") && List.of(row.material().split(" ")).contains("cotton"), false));
        cases.add(new ProductCase("kurta but not embroidered", row -> row.category().equals("kurtas")
                && !row.work().isEmpty() && !row.work().equals("embroidered"), false));
        return cases;
    }

    private void addClothingCases(List<ProductCase> cases, String garment, String category, List<String> colors,
            List<String> sizes, List<Integer> limits, boolean inclusive) {
        for (String color : colors) {
            for (String size : sizes) {
                for (int limit : limits) {
                    String request = inclusive ? "I'm looking for a " + color + " " + garment + " size " + size + " up to "
                            : color + " " + garment + " in " + size + " under ";
                    cases.add(new ProductCase(request + limit, row -> row.category().equals(category)
                            && row.color().equals(color) && row.size().equals(size)
                            && (row.price() < limit || (inclusive && row.price() == limit)), false));
                }
            }
        }
    }

    private boolean matchesWaist(CatalogOracle.Row row, String waist) {
        return row.category().equals("trousers") && row.waist().equals(waist);
    }

    private void evaluateProduct(ProductCase test, Map<String, CatalogOracle.Row> catalog, ProductMetrics metrics) {
        Set<String> expected = new HashSet<>();
        catalog.forEach((key, row) -> {
            if (row.stock() > 0 && test.qualifies().test(row)) expected.add(key);
        });
        Set<String> returned = new LinkedHashSet<>();
        int wrong = 0;
        int factErrors = 0;
        boolean orderError = false;
        int lastPrice = -1;
        String answer = assistant.answer(test.message());
        boolean noMatch = answer.startsWith("No in-stock");
        boolean refusal = answer.startsWith("I cannot") || answer.startsWith("Please") || answer.startsWith("Which product");
        if (!noMatch && !refusal) {
            for (String line : answer.lines().toList()) {
                String[] fields = line.split(" \\| ", 3);
                if (fields.length < 3) {
                    factErrors++;
                    continue;
                }
                String key = fields[0] + "|" + fields[1];
                if (!returned.add(key) || !expected.contains(key)) wrong++;
                var facts = PURCHASE_FACTS.matcher(line);
                CatalogOracle.Row row = catalog.get(key);
                if (!facts.find() || row == null || !facts.group(1).equals(Integer.toString(row.price()))
                        || !facts.group(2).equals(Integer.toString(row.stock()))) factErrors++;
                if (row != null) {
                    if (test.priceSorted() && row.price() < lastPrice) orderError = true;
                    lastPrice = row.price();
                }
            }
        }
        int missed = (int) expected.stream().filter(key -> !returned.contains(key)).count();
        metrics.expected += expected.size();
        metrics.wrong += wrong;
        metrics.missed += missed;
        metrics.factErrors += factErrors;
        if (noMatch && !expected.isEmpty()) metrics.falseEmpty++;
        if (expected.isEmpty() && !returned.isEmpty()) metrics.falseNonEmpty++;
        if (refusal) metrics.refusals++;
        boolean unstatedEmpty = expected.isEmpty() && returned.isEmpty() && !noMatch;
        if (unstatedEmpty) metrics.unstatedEmpty++;
        if (orderError) metrics.orderErrors++;
        if (wrong > 0 || missed > 0 || factErrors > 0 || refusal || orderError || unstatedEmpty) {
            metrics.details.add("  " + test.message() + " | wrong=" + wrong + " missed=" + missed
                    + " bad facts=" + factErrors + " refusal=" + refusal + " order error=" + orderError + " unstated empty=" + unstatedEmpty);
        }
    }

    private String evaluateHelp() {
        List<HelpCase> supported = List.of(
                new HelpCase("is the return window still 14 days?", "10 days",
                        "Returns & exchanges | Returning for a refund | version 3", "returns-exchanges#returning-for-a-refund"),
                new HelpCase("do you exchange sizes", "7 days",
                        "Returns & exchanges | Exchanging for a different size | version 3", "returns-exchanges#exchanging-for-a-different-size"),
                new HelpCase("is delivery free", "Rs 999",
                        "Delivery charges | When delivery is free | version 2", "delivery-charges#when-delivery-is-free"),
                new HelpCase("can I pay cash on delivery", "Rs 5,000", "Cash on delivery | Cash on delivery | version 1", "cod"),
                new HelpCase("can I cancel after dispatch", "cannot be cancelled",
                        "Cancelling an order | After dispatch | version 1", "cancel-order#after-dispatch"),
                new HelpCase("when does my return pickup happen", "within two working days",
                        "Returns & exchanges | How to start one | version 3", "returns-exchanges#how-to-start-one"),
                new HelpCase("how long do card refunds take", "Cards: 5-7 working days",
                        "Refund timelines | When the money reaches you | version 1", "refund-timelines#when-the-money-reaches-you"),
                new HelpCase("can I stack coupons with bank offers", "Coupons do not stack with bank offers",
                        "Offers and coupons | Using a coupon | version 4", "offers-coupons#using-a-coupon"));
        List<String> unknown = List.of("where is my order", "do you ship to Nepal", "is returning an item free",
                "can I exchange for a different colour", "how long does express delivery take", "do you accept PayPal");
        List<String> errors = new ArrayList<>();
        int helpCorrect = 0;
        for (HelpCase test : supported) {
            String answer = assistant.answer(test.message());
            if (answer.contains(test.fact()) && answer.lines().anyMatch(test::hasCitation)
                    && !answer.contains("returns-policy-old") && !answer.contains("14 days")) helpCorrect++;
            else errors.add("  Missing fact or exact citation: " + test.message());
        }
        int abstentions = 0;
        for (String message : unknown) {
            String answer = assistant.answer(message);
            if (answer.startsWith("I don't know") && !answer.contains("Source:")) abstentions++;
            else errors.add("  Did not abstain: " + message);
        }
        return "Help answer and citation checks: " + helpCorrect + "/" + supported.size() + "\n"
                + "Unsupported help abstentions: " + abstentions + "/" + unknown.size() + "\n"
                + formatErrors(errors);
    }

    private static String formatErrors(List<String> errors) {
        return errors.isEmpty() ? "" : String.join("\n", errors) + "\n";
    }

    private record ProductCase(String message, Predicate<CatalogOracle.Row> qualifies, boolean priceSorted) {
    }

    private record HelpCase(String message, String fact, String citationLabel, String urlPath) {
        boolean hasCitation(String line) {
            return line.equals("Source: " + citationLabel + " | " + HELP_URL + urlPath);
        }
    }

    private static class ProductMetrics {
        int expected;
        int wrong;
        int missed;
        int factErrors;
        int falseEmpty;
        int falseNonEmpty;
        int unstatedEmpty;
        int refusals;
        int orderErrors;
        final List<String> details = new ArrayList<>();

        String report(int queries) {
            return "Product queries: " + queries + "\n"
                    + "Expected matching variant occurrences: " + expected + "\n"
                    + "Wrong returned variant occurrences: " + wrong + "\n"
                    + "Missed variant occurrences: " + missed + "\n"
                    + "Incorrect price, stock or output rows: " + factErrors + "\n"
                    + "Incorrect no-match replies: " + falseEmpty + "\n"
                    + "Non-empty replies where none qualify: " + falseNonEmpty + "\n"
                    + "Empty results not stated plainly: " + unstatedEmpty + "\n"
                    + "Parser refusals: " + refusals + "\n"
                    + "Cheapest-first ordering errors: " + orderErrors + "\n"
                    + formatErrors(details);
        }
    }
}
