package com.nushop.assistant.constants;

import java.util.List;

public final class EvaluationRunnerTestConstants {
    public static final List<String> EXPECTED_REPORT_LINES = List.of(
            "Product queries: 122", "Expected matching variant occurrences: 467",
            "Wrong returned variant occurrences: 0",
            "Missed variant occurrences: 0", "Incorrect price, stock or output rows: 0",
            "Incorrect no-match replies: 0", "Non-empty replies where none qualify: 0",
            "Empty results not stated plainly: 0", "Parser refusals: 0",
            "Cheapest-first ordering errors: 0", "Help answer and citation checks: 8/8",
            "Unsupported help abstentions: 6/6");

    private EvaluationRunnerTestConstants() {
    }
}
