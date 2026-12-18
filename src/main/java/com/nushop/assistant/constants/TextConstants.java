package com.nushop.assistant.constants;

import java.util.regex.Pattern;

public final class TextConstants {
    public static final String EMPTY_TEXT = "";
    public static final String SPACE = " ";
    public static final char SPACE_CHARACTER = ' ';
    public static final String LINE_BREAK = "\n";
    public static final String PARAGRAPH_BREAK = LINE_BREAK + LINE_BREAK;
    public static final String LINE_BREAK_REGEX = "\\R";
    public static final Pattern APOSTROPHES_PATTERN = Pattern.compile("[’']");
    public static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");

    private TextConstants() {
    }
}
