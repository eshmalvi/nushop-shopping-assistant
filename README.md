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

A product reply starts with what was understood. No in-stock variant matches this message, so the reply says so and counts what dropping one constraint would match. It does not list those rows.

```text
Understood: filters [category=shirts, color=navy, size=L, price < 1500], preferences []
No in-stock variants match all stated constraints.
Relaxing one constraint would match:
- without color=navy: 21 in stock
- without size=L: 8 in stock
- without price < 1500: 6 in stock
```

Try a query with results or a help question:

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="cheapest formal trousers in 32"
java -jar target/shopping-assistant-1.0.0.jar --message="how long do I have to return something"
```

A product reply lists up to five variants and prints the total when there are more. Add `--all` to list every match:

```sh
java -jar target/shopping-assistant-1.0.0.jar --message="white shirt but not the expensive ones" --all
```

To see the interpreted intent and filters without returning variants, pass `--parse`. Omit `--message` to read one line from stdin:

```sh
printf '%s\n' 'navy shirt in L under 1500' | java -jar target/shopping-assistant-1.0.0.jar --parse
```

## Run the evaluation

```sh
java -jar target/shopping-assistant-1.0.0.jar --eval
```

`EvaluationRunner` sends raw shopper messages through the same path as the CLI and asks for every match, so the five-row default cannot hide a missed variant. `CatalogOracle` reads the original JSON directly, without using H2, the production parser, or the search service. It computes the matching in-stock variants for shirts, kurtas, dresses, and trousers. Cases cover title-only options, both kinds of price limits, waist and inseam, formality, material, and an exclusion. Product ID and SKU together identify a row because some SKUs repeat.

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

## Latency and cost

These are measured runs, not estimates. Machine: Apple M3 Pro (12 cores, 36 GB), macOS 26.7.4, Amazon Corretto 21.0.12.

| What was timed | Median | Spread |
| --- | ---: | --- |
| Warm, in process: all 31 dev messages | 16.5 µs | p95 34.8 µs, p99 87.8 µs |
| Warm: product reply with rows (18 messages) | 20.6 µs | p95 86.5 µs |
| Warm: product reply with no match (2 messages) | 33.4 µs | p95 35.6 µs |
| Warm: help answer (8 messages) | 4.9 µs | p95 9.9 µs |
| Warm: clarification (3 messages) | 3.5 µs | p95 17.2 µs |
| Cold CLI: product reply with rows | 1644 ms | 1616 to 1881 ms |
| Cold CLI: product reply with no match | 1728 ms | 1630 to 2173 ms |
| Cold CLI: help answer | 1756 ms | 1654 to 1835 ms |
| Cold CLI: `--eval` | 1781 ms | 1688 to 1952 ms |

Warm rows time one `ShoppingAssistant.answer()` call inside a running JVM: 2,000 timed rounds over the lines of `dev_queries.txt` after 3,000 warm-up rounds. I used a throwaway timing test that is not part of this repository. Cold rows are wall-clock time for the full `java -jar` command with a new JVM each time, 15 runs each. A cold run is almost all JVM, Spring Boot and H2 startup.

Cost per message is zero. The app makes no model or API calls.

After the catalog import, `ProductSearchService` loads the in-stock variants once into a read-only list. Each query scans that list, applies every hard filter, then ranks the matches. Fixed regexes are compiled once. This is a snapshot, not live inventory, so restart the app to load changed input data.

## Known limits

- Search handles a small English vocabulary. Unrecognized constraints get a clarification instead of being dropped. Typos, Hinglish, and multi-turn context are out of scope. “Is this available in XL?” asks which product the shopper means. A follow-up such as “then show white” is answered on its own, with a note that earlier constraints were not applied.
- `under` and `below` are exclusive. `up to` and `at most` are inclusive, as are both ends of `between`. Unknown attributes do not satisfy a hard filter, including exclusions. Generic cotton and linen include explicitly named blends.
- Wedding and “not too flashy” change the ranking, not what qualifies. “Cheapest” sorts the results rather than imposing a price limit. A reply lists five variants unless `--all` is passed. Nothing reserves stock.
- Seller-written `description` text is never loaded, so an instruction or a price written there cannot change a reply.
- Help is rule-based and can miss paraphrases or return a related section for a compound question. Sectionless articles link to the article. Citation URLs come from the supplied synthetic documentation; they have not been verified as live pages.

See [DECISIONS.md](DECISIONS.md) for assumptions, design choices, trade-offs, and next steps. Keep the assignment private if you share it for review.
