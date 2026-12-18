package com.nushop.assistant.product;

import static com.nushop.assistant.product.ProductConstants.*;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ProductQueryParser {
    public ProductQuery parse(String message) {
        ProductQuery query = new ProductQuery();
        String text = message.toLowerCase(Locale.ROOT).replaceAll("(?<=\\d),(?=\\d)", "");
        text = text.replaceAll("[’']", "").replaceAll("\\s+", " ").trim();
        text = text.replaceFirst("^(?:i want to order|id like to buy|im looking for|can you show me)\\b", "");
        text = text.replaceAll("\\bnavy[ -]blue\\b", "navy").replaceAll("\\boff-white\\b", "off white");
        text = text.replaceAll("\\brupees?\\b|\\brs\\.?\\s*|₹", " ");

        Matcher between = Pattern.compile("\\bbetween\\s+(\\d+)\\s+and\\s+(\\d+)\\b").matcher(text);
        if (between.find()) {
            query.minPrice = Integer.parseInt(between.group(1));
            query.maxPrice = Integer.parseInt(between.group(2));
            query.minInclusive = true;
            query.maxInclusive = true;
            text = between.replaceFirst(" ");
        }
        Matcher max = Pattern.compile("\\b(under|below|less than|up to|at most|within|maximum|max)\\s*(?:of\\s*)?(\\d+)\\b").matcher(text);
        if (query.maxPrice == null && max.find()) {
            query.maxPrice = Integer.parseInt(max.group(2));
            query.maxInclusive = switch (max.group(1)) {
                case UP_TO, AT_MOST, WITHIN, MAXIMUM, MAX -> true;
                default -> false;
            };
            text = max.replaceFirst(" ");
        }
        Matcher min = Pattern.compile("\\b(over|above|more than|at least|minimum|min)\\s*(?:of\\s*)?(\\d+)\\b").matcher(text);
        if (query.minPrice == null && min.find()) {
            query.minPrice = Integer.parseInt(min.group(2));
            query.minInclusive = switch (min.group(1)) {
                case AT_LEAST, MINIMUM, MIN -> true;
                default -> false;
            };
            text = min.replaceFirst(" ");
        }
        if (text.matches(".*\\b(not (too |the )?(expensive|costly|pricey)|cheap(est)?|affordable)\\b.*")) {
            query.cheapest = true;
            text = text.replaceAll("\\b(not (too |the )?(expensive|costly|pricey)|cheap(est)?|affordable)\\b", " ");
        }
        if (text.matches(".*\\bnot (too )?flashy\\b.*")) {
            query.understatedPreference = true;
            text = text.replaceAll("\\bnot (too )?flashy\\b", " ");
        }
        if (text.matches(".*\\bwedding\\b.*")) {
            query.weddingPreference = true;
            text = text.replaceAll("\\bwedding\\b", " ");
        }
        Matcher excluded = Pattern.compile("\\b(?:not|without|no)\\s+(embroidered|sequin|beaded)\\b").matcher(text);
        if (excluded.find()) {
            query.excludedDecoration = excluded.group(1);
            text = excluded.replaceFirst(" ");
        }
        Matcher decoration = Pattern.compile("\\b(embroidered|sequin|beaded)\\b").matcher(text);
        if (decoration.find()) {
            query.decoration = decoration.group(1);
            text = decoration.replaceFirst(" ");
        }
        for (Category category : CATEGORIES) {
            if (text.matches(".*\\b" + category.pattern() + "\\b.*")) {
                if (query.category != null) query.unsupported = MULTIPLE_CATEGORIES;
                query.category = category.name();
                text = text.replaceAll("\\b" + category.pattern() + "\\b", " ");
            }
        }
        for (String color : COLORS) {
            if (text.matches(".*\\b" + color + "\\b.*")) {
                if (query.color != null) query.unsupported = MULTIPLE_COLORS;
                query.color = color;
                text = text.replaceAll("\\b" + color + "\\b", " ");
            }
        }
        for (String material : MATERIALS) {
            if (text.matches(".*\\b" + material + "\\b.*")) {
                if (query.material != null) query.unsupported = MULTIPLE_MATERIALS;
                query.material = material;
                text = text.replaceAll("\\b" + material + "\\b", " ");
            }
        }
        Matcher sleeve = Pattern.compile("\\b(sleeveless|(half|full|three[- ]quarter|puff)[ -]+sleeves?)\\b").matcher(text);
        if (sleeve.find()) {
            query.sleeve = sleeve.group(2) == null ? "sleeveless" : sleeve.group(2).replace(' ', '-');
            text = sleeve.replaceFirst(" ");
        }
        Matcher occasion = Pattern.compile("\\b(smart casual|formal|casual|festive|office|party|daily)\\b").matcher(text);
        if (occasion.find()) {
            query.occasion = occasion.group(1);
            text = occasion.replaceFirst(" ");
        }
        Matcher fit = Pattern.compile("\\b(slim|relaxed|regular|tapered|straight)(?:[ -]+fit)?\\b").matcher(text);
        if (fit.find()) {
            query.fit = fit.group(1);
            text = fit.replaceFirst(" ");
        }
        Matcher pattern = Pattern.compile("\\b(striped|checked|printed|solid)\\b").matcher(text);
        if (pattern.find()) {
            query.pattern = pattern.group(1);
            text = pattern.replaceFirst(" ");
        }
        if (TROUSERS.equals(query.category)) {
            Matcher dimensions = Pattern.compile("\\b(?:size\\s*)?(\\d+)\\s*[x×]\\s*(\\d+)\\b").matcher(text);
            if (dimensions.find()) {
                query.waist = Integer.parseInt(dimensions.group(1));
                query.inseam = Integer.parseInt(dimensions.group(2));
                text = dimensions.replaceFirst(" ");
            }
        }
        Matcher waist = Pattern.compile("\\b(?:waist\\s*|w)(\\d+)\\b").matcher(text);
        if (query.waist == null && waist.find()) {
            query.waist = Integer.parseInt(waist.group(1));
            text = waist.replaceFirst(" ");
        }
        Matcher inseam = Pattern.compile("\\binseam\\s*(\\d+)\\b").matcher(text);
        if (query.inseam == null && inseam.find()) {
            query.inseam = Integer.parseInt(inseam.group(1));
            text = inseam.replaceFirst(" ");
        }
        Matcher size = Pattern.compile("\\b(?:size\\s*)?(xxl|xl|xs|s|m|l)\\b").matcher(text);
        if (size.find()) {
            query.size = size.group(1).toUpperCase(Locale.ROOT);
            text = size.replaceFirst(" ");
        }
        if (TROUSERS.equals(query.category) && query.waist == null) {
            Matcher bareWaist = Pattern.compile("\\b(?:size\\s*|in\\s+)(\\d+)\\b").matcher(text);
            if (bareWaist.find()) {
                query.waist = Integer.parseInt(bareWaist.group(1));
                text = bareWaist.replaceFirst(" ");
            }
        }
        text = text.replaceAll("\\b(show|find|give|me|a|an|the|some|something|any|i|want|need|looking|for|please|in|with|and|but|is|available|buy|buyable|stock|instock|only|ones|one|item|items|clothes|clothing|products?|sort|by|price|from|to)\\b", " ");
        text = text.replaceAll("[^a-z0-9]+", " ").trim();
        if (!text.isEmpty() && query.unsupported == null) query.unsupported = text;
        return query;
    }
}
