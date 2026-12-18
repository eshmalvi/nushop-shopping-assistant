# NuShop Shopping Assistant

A small Java 21 command-line assistant. It loads the supplied catalog into an embedded H2 database and answers product and policy questions. No database server or API key is needed.

## Setup

Install Java 21 and Maven 3.9 or later, then run this from the project folder:

```sh
mvn verify
```

The first build downloads dependencies. It runs the tests and creates `target/shopping-assistant-1.0.0.jar`.

## Run one message

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="navy shirt in L under 1500"
```

Other examples:

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="cheapest formal trousers in 32"
java -jar target/shopping-assistant-1.0.0.jar --message="how long do I have to return something"
```

## Run the evaluation

```sh
java -jar target/shopping-assistant-1.0.0.jar --eval
```

The evaluation sends 60 generated raw shirt queries through the assistant. An independent scan of the original JSON computes matching in-stock variants using category, colour, size and an exclusive price limit. Product ID and SKU together identify a result because some SKUs repeat.

- **Wrong returned variant occurrences:** results outside the expected set. A wrong match can mislead a shopper.
- **Missed variant occurrences:** expected results not shown. The same variant may count in more than one query.
- **Incorrect no-match replies:** the assistant said no match when the expected set was not empty.
- **Non-empty replies where none qualify:** results when the expected set was empty.
- **Parser refusals:** generated valid queries the assistant could not interpret.
- **Help checks:** four hand-checked answer and citation cases; two unsupported-question abstention cases.

Last local run: 60 product queries, 155 expected variant occurrences, zero wrong or missed occurrences, zero false empty or false non-empty replies, zero parser refusals; help 4/4 and abstentions 2/2. **This is a narrow, template-based evaluation, not a claim that unseen questions are all correct.** It does not measure trousers, other garment types, subjective ranking, or alternative phrasing. The title convention is interpreted in both the app and the oracle, so a shared interpretation mistake can escape detection.

## Known limits

The parser supports a small English vocabulary, not every phrasing. It asks for clarification on leftover words rather than intentionally dropping them. No conversation history, typo correction, Hinglish, or live order tracking is provided. Help routing covers only a subset of article questions and may select a relevant section for a question it does not fully answer; treat it as a prototype, not a production help desk. Sectionless articles link to the article itself. The store URLs come from the supplied synthetic data and were not independently verified as live pages.

`under` and `below` are exclusive; `up to` and `at most` are inclusive. Unknown required attributes are excluded. Generic cotton and linen include blends that explicitly contain those words. Wedding and not-too-flashy are ranking preferences, not hard filters. All qualifying results are printed. The program reads the catalog snapshot and cannot reserve or update stock.
