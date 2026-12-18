# NuShop Shopping Assistant

A Java 21 command-line assistant. It loads the supplied catalog into in-memory H2 via Spring Data JPA and answers product and policy questions. No database server, model API, or keys are needed.

## Setup

Install Java 21 and Maven 3.9 or later. From the project folder, run:

```sh
mvn verify
```

The first build downloads dependencies. The Spring Boot parent in `pom.xml` pins the managed dependency versions. The build runs the tests and creates `target/shopping-assistant-1.0.0.jar`. Lombok generates constructors and getters during compilation; enable annotation processing in your IDE if editing the project.

## Run one message

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="navy shirt in L under 1500"
```

That message has no matching in-stock variant. Try a query with results or a help question:

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="cheapest formal trousers in 32"
java -jar target/shopping-assistant-1.0.0.jar --message="how long do I have to return something"
```

To see the interpreted intent and filters without returning variants, pass `--parse`. Omit `--message` to read one line from stdin:

```sh
printf '%s\n' 'navy shirt in L under 1500' | java -jar target/shopping-assistant-1.0.0.jar --parse
```

## Run the evaluation

```sh
java -jar target/shopping-assistant-1.0.0.jar --eval
```

`EvaluationRunner` sends raw shopper messages through the same path as the CLI. `CatalogOracle` reads the original JSON directly, without using H2, the production parser, or the search service. It computes the matching in-stock variants for shirts, kurtas, dresses, and trousers. Cases cover title-only options, both kinds of price limits, waist and inseam, formality, material, and an exclusion. Product ID and SKU together identify a row because some SKUs repeat.

| Metric | Local result | What it checks |
| --- | ---: | --- |
| Product queries | 122 | 120 generated queries and two additional material/exclusion cases |
| Expected variant occurrences | 467 | A variant can qualify for several queries |
| Wrong / missed variant occurrences | 0 / 0 | Extra or duplicate rows, and qualifying rows not shown |
| Incorrect price, stock, or output rows | 0 | Printed price and stock must match that exact catalog record |
| Incorrect empty / non-empty replies | 0 / 0 | A false no-match, or showing items when none qualify |
| Empty results not stated plainly | 0 | An actually empty answer needs a clear no-match reply |
| Parser refusals / cheapest-order errors | 0 / 0 | Refused valid test messages, or out-of-order prices on tested cheapest queries |
| Help answer and citation checks | 8/8 | Expected fact, article, section, version, and URL; no superseded return policy |
| Unsupported help abstentions | 6/6 | Unknown facts or live order details are not guessed |

The report lists failing cases separately. `mvn verify` also runs these checks as a regression test. **The blind spot is language coverage:** most queries come from a few templates, and the title convention is interpreted in both the app and the oracle. The zero-error results do not measure real shopper phrasing, subjective ranking, or all policy combinations.

## Architecture

```mermaid
flowchart TB
    subgraph startup[Startup data loading]
        catalog["Bundled catalog.json"] --> loader["CatalogLoader"]
        loader -->|VariantRepository| db[(In-memory H2)]
        db -->|load in-stock rows once| snapshot["In-stock snapshot"]
        articles["Bundled help Markdown"] --> helpLoader["HelpArticleLoader"]
        helpLoader -->|current articles only| sections["HelpSection list"]
    end

    subgraph handling[Message handling]
        cli["AssistantCommand"] --> assistant["ShoppingAssistant"]
        assistant -->|help intent| help["HelpService"]
        assistant -->|product request| parser["ProductQueryParser"]
        assistant -->|missing input or product reference| clarify["Clarification"]
        parser -->|unsupported or ambiguous request| clarify
        parser -->|supported ProductQuery| search["ProductSearchService"]
        search --> products["Ranked variants or explicit no-match"]
        help --> policy["Cited policy text or abstention"]
    end

    subgraph evaluation[Evaluation]
        oracle["CatalogOracle"] -->|raw variant rows| runner["EvaluationRunner"]
        runner --> metrics["Regression metrics"]
    end

    snapshot --> search
    sections --> help
    catalog -->|independent JSON read| oracle
    runner -->|test messages| assistant
```

Notes on the diagram are in [README-ARCHITECTURE.md](README-ARCHITECTURE.md).

## Code layout

- `ShoppingAssistantApplication` starts Spring Boot. `ShoppingAssistant` routes each message.
- `cli` reads command-line arguments.
- `product` loads the catalog, parses product requests, and filters in-stock variants.
- `help` loads current help articles and answers policy questions with citations.
- `evaluation` checks the assistant against the catalog and policy examples.
- `constants` holds named values in separate classes by purpose.

The tests follow the same feature packages under `src/test/java`. Their fixtures live in the
test source tree’s `constants` package, separate from the values used by the application.

## Search performance

After the catalog import, `ProductSearchService` loads the in-stock variants once into a read-only list. Each query scans that snapshot, applies every hard filter, then ranks all matches. It does not reload the same rows through JPA for each request. Fixed parser, help, availability, and material regexes are compiled once; each match uses a new `Matcher`.

This is a process-local catalog snapshot, not live inventory. Restart the app to load changed input data. No inverted index or external cache is needed for 537 variants. Fresh CLI launches still pay Spring Boot, H2, and catalog-import startup costs.

## Known limits

- Search handles a small English vocabulary. Unrecognized constraints get a clarification instead of being dropped. Typos, Hinglish, and multi-turn context are out of scope. “Is this available in XL?” asks which product the shopper means.
- `under` and `below` are exclusive. `up to` and `at most` are inclusive, as are both ends of `between`. Unknown attributes do not satisfy a hard filter, including exclusions. Generic cotton and linen include explicitly named blends.
- Wedding and “not too flashy” change the ranking, not what qualifies. “Cheapest” sorts the results rather than imposing a price limit. The CLI prints all qualifying variants and never reserves stock.
- Help is rule-based and can miss paraphrases or return a related section for a compound question. Sectionless articles link to the article. Citation URLs come from the supplied synthetic documentation; they have not been verified as live pages.

See [DECISIONS.md](DECISIONS.md) for requirements, data model, and design choices. Keep the assignment private if you share it for review.
