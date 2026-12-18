package com.nushop.assistant;

public final class AssistantConstants {
    public static final String EMPTY_MESSAGE = "Please provide a message.";
    public static final String PRODUCT_REFERENCE = "Which product do you mean? Tell me the product name or what you are looking for.";
    public static final String UNREADABLE_NUMBER = "I cannot read that number. Please clarify.";
    public static final String CLOTHING_REQUEST = "Please tell me what kind of clothing you are looking for.";
    public static final String NO_MATCH = "No in-stock variants match all stated constraints.";
    public static final String EMPTY_INTENT = "Intent: clarification (empty message)";
    public static final String HELP_INTENT = "Intent: help";
    public static final String PRODUCT_REFERENCE_INTENT = "Intent: clarification (which product?)";
    public static final String NUMBER_INTENT = "Intent: clarification (unreadable number)";
    public static final String INVALID_CLI_MESSAGE = "Please provide one non-empty message with --message=...";
    public static final String MESSAGE_OPTION = "message";
    public static final String PARSE_OPTION = "parse";
    public static final String EVAL_OPTION = "eval";

    private AssistantConstants() {
    }
}
