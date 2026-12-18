package com.nushop.assistant.cli;

import static com.nushop.assistant.constants.AssistantConstants.ALL_OPTION;
import static com.nushop.assistant.constants.AssistantConstants.ALL_VARIANTS;
import static com.nushop.assistant.constants.AssistantConstants.INVALID_CLI_MESSAGE;
import static com.nushop.assistant.constants.AssistantConstants.MAX_SHOWN_VARIANTS;
import static com.nushop.assistant.constants.AssistantConstants.MESSAGE_OPTION;
import static com.nushop.assistant.constants.AssistantConstants.PARSE_OPTION;

import com.nushop.assistant.ShoppingAssistant;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(3)
public class AssistantCommand implements ApplicationRunner {
    private final ShoppingAssistant assistant;

    @Override
    public void run(ApplicationArguments args) throws IOException {
        boolean parseOnly = args.containsOption(PARSE_OPTION);
        if (!args.containsOption(MESSAGE_OPTION) && !parseOnly) return;
        if (!args.containsOption(MESSAGE_OPTION)) {
            BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            System.out.println(assistant.explain(input.readLine()));
            return;
        }
        List<String> messages = args.getOptionValues(MESSAGE_OPTION);
        if (messages == null || messages.size() != 1 || messages.get(0).isBlank()) {
            System.out.println(INVALID_CLI_MESSAGE);
            return;
        }
        String message = messages.get(0);
        int limit = args.containsOption(ALL_OPTION) ? ALL_VARIANTS : MAX_SHOWN_VARIANTS;
        System.out.println(parseOnly ? assistant.explain(message) : assistant.answer(message, limit));
    }
}
