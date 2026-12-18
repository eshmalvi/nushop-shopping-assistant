package com.nushop.assistant.evaluation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EvaluationRunnerTest {
    @Autowired EvaluationRunner evaluation;

    @Test
    void generatedQueriesAndPolicyChecksPassTheRegressionGate() throws Exception {
        String report = evaluation.report();
        List<String> expected = List.of("Product queries: 122", "Expected matching variant occurrences: 467",
                "Wrong returned variant occurrences: 0",
                "Missed variant occurrences: 0", "Incorrect price, stock or output rows: 0",
                "Incorrect no-match replies: 0", "Non-empty replies where none qualify: 0",
                "Empty results not stated plainly: 0", "Parser refusals: 0",
                "Cheapest-first ordering errors: 0", "Help answer and citation checks: 8/8",
                "Unsupported help abstentions: 6/6");
        for (String line : expected) assertTrue(report.lines().anyMatch(line::equals), () -> report);
    }
}
