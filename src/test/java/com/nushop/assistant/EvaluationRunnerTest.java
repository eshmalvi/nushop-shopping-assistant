package com.nushop.assistant;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EvaluationRunnerTest {
    @Autowired EvaluationRunner evaluation;

    @Test
    void runsTheRawMessageEvaluationAndPrintsSeparateMetrics() throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            evaluation.run(new DefaultApplicationArguments("--eval"));
        } finally {
            System.setOut(original);
        }
        String report = output.toString(StandardCharsets.UTF_8);
        assertTrue(report.contains("Generated product queries: 60"));
        assertTrue(report.contains("Wrong returned variant occurrences:"));
        assertTrue(report.contains("Missed variant occurrences:"));
        assertTrue(report.contains("Help answer and citation checks:"));
    }
}
