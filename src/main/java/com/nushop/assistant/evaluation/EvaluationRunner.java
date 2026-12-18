package com.nushop.assistant.evaluation;

import static com.nushop.assistant.constants.AssistantConstants.EVAL_OPTION;
import static com.nushop.assistant.constants.CatalogOracleConstants.*;
import static com.nushop.assistant.constants.EvaluationConstants.*;
import static com.nushop.assistant.constants.TextConstants.EMPTY_TEXT;
import static com.nushop.assistant.constants.TextConstants.LINE_BREAK;
import static com.nushop.assistant.constants.TextConstants.SPACE;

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
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(3)
public class EvaluationRunner implements ApplicationRunner {
    private final ShoppingAssistant assistant;
    private final ObjectMapper objectMapper;

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (args.containsOption(EVAL_OPTION)) System.out.print(report());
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
        addClothingCases(cases, SHIRT, SHIRTS, SHIRT_COLORS, SHIRT_SIZES, List.of(1000, 1500, 2500), false);
        addClothingCases(cases, KURTA, KURTAS, KURTA_COLORS, KURTA_SIZES, List.of(1349, 2100), true);
        addClothingCases(cases, DRESS, DRESSES, DRESS_COLORS, DRESS_SIZES, List.of(1550, 3000), true);
        for (String waist : WAIST_SIZES) {
            cases.add(new ProductCase(CHEAPEST_TROUSER_QUERY_FORMAT.formatted(waist),
                    row -> matchesWaist(row, waist) && row.occasion().equals(FORMAL_OCCASION), true));
            cases.add(new ProductCase(BELOW_BUDGET_TROUSER_QUERY_FORMAT.formatted(waist),
                    row -> matchesWaist(row, waist) && row.price() < 2100, false));
            for (String inseam : INSEAM_LENGTHS) {
                cases.add(new ProductCase(TROUSER_RANGE_QUERY_FORMAT.formatted(waist, inseam),
                        row -> matchesWaist(row, waist) && row.inseam().equals(inseam)
                                && row.price() >= 1500 && row.price() <= 2500, false));
            }
        }
        cases.add(new ProductCase(COTTON_KURTA_QUERY, row -> row.category().equals(KURTAS)
                && row.size().equals(LARGE_SIZE) && List.of(row.material().split(SPACE)).contains(COTTON), false));
        cases.add(new ProductCase(NON_EMBROIDERED_KURTA_QUERY, row -> row.category().equals(KURTAS)
                && !row.work().isEmpty() && !row.work().equals(EMBROIDERED_WORK), false));
        return cases;
    }

    private void addClothingCases(List<ProductCase> cases, String garment, String category, List<String> colors,
            List<String> sizes, List<Integer> limits, boolean inclusive) {
        String queryFormat = inclusive ? INCLUSIVE_BUDGET_QUERY_FORMAT : EXCLUSIVE_BUDGET_QUERY_FORMAT;
        for (String color : colors) {
            for (String size : sizes) {
                for (int limit : limits) {
                    String request = queryFormat.formatted(color, garment, size, limit);
                    cases.add(new ProductCase(request, row -> row.category().equals(category)
                            && row.color().equals(color) && row.size().equals(size)
                            && (row.price() < limit || (inclusive && row.price() == limit)), false));
                }
            }
        }
    }

    private boolean matchesWaist(CatalogOracle.Row row, String waist) {
        return row.category().equals(TROUSERS) && row.waist().equals(waist);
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
        boolean noMatch = answer.startsWith(NO_MATCH_PREFIX);
        boolean refusal = answer.startsWith(CANNOT_PREFIX) || answer.startsWith(PLEASE_PREFIX)
                || answer.startsWith(PRODUCT_REFERENCE_PREFIX);
        if (!noMatch && !refusal) {
            for (String line : answer.lines().toList()) {
                String[] fields = line.split(PRODUCT_FIELD_SEPARATOR_REGEX, 3);
                if (fields.length < 3) {
                    factErrors++;
                    continue;
                }
                String key = fields[0] + ROW_KEY_SEPARATOR + fields[1];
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
            metrics.details.add(PRODUCT_DETAIL_FORMAT.formatted(test.message(), wrong, missed, factErrors,
                    refusal, orderError, unstatedEmpty));
        }
    }

    private String evaluateHelp() {
        List<String> errors = new ArrayList<>();
        int helpCorrect = 0;
        for (HelpCase test : SUPPORTED_HELP_CASES) {
            String answer = assistant.answer(test.message());
            if (answer.contains(test.fact()) && answer.lines().anyMatch(test::hasCitation)
                    && !answer.contains(OBSOLETE_RETURNS_SLUG) && !answer.contains(OBSOLETE_RETURN_WINDOW)) helpCorrect++;
            else errors.add(MISSING_FACT_OR_CITATION_FORMAT.formatted(test.message()));
        }
        int abstentions = 0;
        for (String message : UNSUPPORTED_HELP_QUERIES) {
            String answer = assistant.answer(message);
            if (answer.startsWith(UNKNOWN_HELP_PREFIX) && !answer.contains(CITATION_PREFIX)) abstentions++;
            else errors.add(DID_NOT_ABSTAIN_FORMAT.formatted(message));
        }
        return HELP_REPORT_FORMAT.formatted(helpCorrect, SUPPORTED_HELP_CASES.size(),
                abstentions, UNSUPPORTED_HELP_QUERIES.size())
                + formatErrors(errors);
    }

    private static String formatErrors(List<String> errors) {
        return errors.isEmpty() ? EMPTY_TEXT : String.join(LINE_BREAK, errors) + LINE_BREAK;
    }

    private record ProductCase(String message, Predicate<CatalogOracle.Row> qualifies, boolean priceSorted) {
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
            return PRODUCT_REPORT_FORMAT.formatted(queries, expected, wrong, missed, factErrors,
                    falseEmpty, falseNonEmpty, unstatedEmpty, refusals, orderErrors)
                    + formatErrors(details);
        }
    }
}
