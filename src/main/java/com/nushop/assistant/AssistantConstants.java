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

    static final String UNSUPPORTED_QUERY_FORMAT = "I cannot reliably interpret: %s. Please clarify.";
    static final String CLARIFICATION_INTENT = "clarification";
    static final String PRODUCT_SEARCH_INTENT = "product search";
    static final String EXPLANATION_FORMAT = "Intent: %s\nFilters: %s\nPreferences: %s";
    static final String UNRECOGNIZED_FORMAT = "\nUnrecognized: %s";
    static final String PRODUCT_PRONOUN_REGEX = ".*\\b(?:this|that|it)\\b.*";
    static final String AVAILABILITY_REGEX = ".*\\b(?:available|in stock)\\b.*";
    static final String FIELD_SEPARATOR = " | ";
    static final String COLOR_FIELD = FIELD_SEPARATOR + "color=";
    static final String SIZE_FIELD = FIELD_SEPARATOR + "size=";
    static final String WAIST_FIELD = FIELD_SEPARATOR + "waist=";
    static final String INSEAM_FIELD = FIELD_SEPARATOR + "inseam=";
    static final String PRICE_FIELD = FIELD_SEPARATOR + "Rs ";
    static final String STOCK_FIELD = FIELD_SEPARATOR + "stock=";

    private AssistantConstants() {
    }
}
