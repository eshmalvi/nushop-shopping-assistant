package com.nushop.assistant;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class ProductCommand implements ApplicationRunner {
    private final ShoppingAssistant assistant;

    public ProductCommand(ShoppingAssistant assistant) {
        this.assistant = assistant;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("message")) return;
        List<String> messages = args.getOptionValues("message");
        if (messages == null || messages.size() != 1 || messages.get(0).isBlank()) {
            System.out.println("Please provide one non-empty message with --message=...");
            return;
        }
        System.out.println(assistant.answer(messages.get(0)));
    }
}
