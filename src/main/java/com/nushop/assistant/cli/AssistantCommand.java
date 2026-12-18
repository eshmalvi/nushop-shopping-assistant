package com.nushop.assistant.cli;

import com.nushop.assistant.ShoppingAssistant;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class AssistantCommand implements ApplicationRunner {
    private final ShoppingAssistant assistant;

    public AssistantCommand(ShoppingAssistant assistant) {
        this.assistant = assistant;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        boolean parseOnly = args.containsOption("parse");
        if (!args.containsOption("message")) {
            if (parseOnly) {
                BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                System.out.println(assistant.explain(input.readLine()));
            }
            return;
        }
        List<String> messages = args.getOptionValues("message");
        if (messages == null || messages.size() != 1 || messages.get(0).isBlank()) {
            System.out.println("Please provide one non-empty message with --message=...");
            return;
        }
        String message = messages.get(0);
        System.out.println(parseOnly ? assistant.explain(message) : assistant.answer(message));
    }
}
