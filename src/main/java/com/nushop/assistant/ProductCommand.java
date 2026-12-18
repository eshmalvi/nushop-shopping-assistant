package com.nushop.assistant;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class ProductCommand implements ApplicationRunner {
    private final ProductQueryParser parser;
    private final ProductSearchService searchService;

    public ProductCommand(ProductQueryParser parser, ProductSearchService searchService) {
        this.parser = parser;
        this.searchService = searchService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("message")) return;
        List<String> messages = args.getOptionValues("message");
        if (messages == null || messages.size() != 1 || messages.get(0).isBlank()) {
            System.out.println("Please provide one non-empty message with --message=...");
            return;
        }
        ProductQuery query = parser.parse(messages.get(0));
        if (query.unsupported != null) {
            System.out.println("I cannot reliably interpret: " + query.unsupported + ". Please clarify.");
            return;
        }
        List<Variant> matches = searchService.search(query);
        if (matches.isEmpty()) {
            System.out.println("No in-stock variants match all stated constraints.");
            return;
        }
        for (Variant variant : matches) {
            System.out.printf("%s | %s | %s | color=%s | size=%s | waist=%s | inseam=%s | Rs %d | stock=%d%n",
                    variant.productId, variant.sku, variant.title, variant.color, variant.size,
                    variant.waist, variant.inseam, variant.price, variant.stock);
        }
    }
}
