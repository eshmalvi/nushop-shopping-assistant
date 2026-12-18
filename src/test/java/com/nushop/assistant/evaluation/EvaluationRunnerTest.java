package com.nushop.assistant.evaluation;

import static com.nushop.assistant.evaluation.EvaluationRunnerTestConstants.EXPECTED_REPORT_LINES;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EvaluationRunnerTest {
    @Autowired EvaluationRunner evaluation;

    @Test
    void generatedQueriesAndPolicyChecksPassTheRegressionGate() throws Exception {
        String report = evaluation.report();
        for (String line : EXPECTED_REPORT_LINES) assertTrue(report.lines().anyMatch(line::equals), () -> report);
    }
}
