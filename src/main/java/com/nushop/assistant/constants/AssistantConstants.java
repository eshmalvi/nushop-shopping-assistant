package com.nushop.assistant.constants;

import java.util.regex.Pattern;

public final class AssistantConstants {
    public static final String EMPTY_MESSAGE = "Please provide a message.";
    public static final String PRODUCT_REFERENCE = "Which product do you mean? Tell me the product name or what you are looking for.";
    public static final String UNREADABLE_NUMBER = "I cannot read that number. Please clarify.";
    public static final String CLOTHING_REQUEST = "Please tell me what you are looking for: shirts, trousers, kurtas or dresses, "
            + "with any colour, size or budget. I can also answer delivery, returns and payment questions.";
    public static final String NO_MATCH = "No in-stock variants match all stated constraints.";
    public static final String RELAXATION_HEADER = "\nRelaxing one constraint would match:";
    public static final String RELAXATION_FORMAT = "\n- without %s: %s in stock";
    public static final String EMPTY_INTENT = "Intent: clarification (empty message)";
    public static final String HELP_INTENT = "Intent: help";
    public static final String PRODUCT_REFERENCE_INTENT = "Intent: clarification (which product?)";
    public static final String NUMBER_INTENT = "Intent: clarification (unreadable number)";
    public static final String INVALID_CLI_MESSAGE = "Please provide one non-empty message with --message=...";
    public static final String MESSAGE_OPTION = "message";
    public static final String PARSE_OPTION = "parse";
    public static final String EVAL_OPTION = "eval";
    public static final String ALL_OPTION = "all";
    public static final int MAX_SHOWN_VARIANTS = 5;
    public static final int ALL_VARIANTS = Integer.MAX_VALUE;

    public static final String UNSUPPORTED_QUERY_FORMAT = "I cannot reliably interpret: %s. Please clarify.";
    public static final String CLARIFICATION_INTENT = "clarification";
    public static final String PRODUCT_SEARCH_INTENT = "product search";
    public static final String EXPLANATION_FORMAT = "Intent: %s\nFilters: %s\nPreferences: %s";
    public static final String UNRECOGNIZED_FORMAT = "\nUnrecognized: %s";
    public static final String UNDERSTOOD_FORMAT = "Understood: filters %s, preferences %s\n";
    public static final String SHOWING_FORMAT = "Showing %s of %s matching in-stock variants. "
            + "Add a category, colour, size or price limit to narrow the list.";
    public static final String FOLLOW_UP_NOTE = "Note: I read one message at a time, so constraints from earlier messages are not applied.";
    public static final Pattern CHAIN_MARKER_PATTERN = Pattern.compile("^\\s*chain:\\s*", Pattern.CASE_INSENSITIVE);
    public static final Pattern FOLLOW_UP_PATTERN = Pattern.compile("\\s*(?:chain:|(?:then|actually|instead|also|and|what about|how about)\\b).*");
    public static final Pattern PRODUCT_PRONOUN_PATTERN = Pattern.compile(".*\\b(?:this|that|it)\\b.*");
    public static final Pattern AVAILABILITY_PATTERN = Pattern.compile(".*\\b(?:available|in stock)\\b.*");
    public static final String FIELD_SEPARATOR = " | ";
    public static final String COLOR_FIELD = FIELD_SEPARATOR + "color=";
    public static final String SIZE_FIELD = FIELD_SEPARATOR + "size=";
    public static final String WAIST_FIELD = FIELD_SEPARATOR + "waist=";
    public static final String INSEAM_FIELD = FIELD_SEPARATOR + "inseam=";
    public static final String PRICE_FIELD = FIELD_SEPARATOR + "Rs ";
    public static final String STOCK_FIELD = FIELD_SEPARATOR + "stock=";

    private AssistantConstants() {
    }
}
