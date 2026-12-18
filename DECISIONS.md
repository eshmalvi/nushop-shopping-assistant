# NuShop Technical Decisions

NuShop is a read-only, single-message shopping assistant. The [architecture diagram](README-ARCHITECTURE.md) shows how the components fit together. The [main README](README.md) contains setup, run commands, and evaluation results.

## Functional requirements

1. Interpret one English shopper message as a product search, a help question, or a request for clarification. `--parse` explains the intent, filters, and preferences without running search.
2. Return only in-stock variants that satisfy **all** hard filters on the same row. Print product ID, SKU, known options, selling price, and stock from that row. Rank only after filtering.
3. State when nothing matches. Ask for clarification when the request is ambiguous or constraints are unsupported. Do not silently relax filters.
4. Answer store-policy questions from current help articles. Cite the article title, section, version, and URL. Abstain when the policy does not cover the question or when it requires live order or refund data.
5. Provide a runnable evaluation that reports distinct failures for matching, displayed facts, empty results, price ordering, and help grounding.

## Non-functional requirements

- **Reproducibility:** The same input and bundled data should produce the same answer and ordering. The packaged app runs locally on Java 21 without a database server, model API, or credentials.
- **Data integrity:** Leave the supplied files unchanged. Read inventory and policies from startup snapshots; do not reserve stock or keep shopper state.
- **Search cost:** Avoid database reads and regex compilation on the query path. At the supplied catalog size (537 variants; 436 in stock), scan the in-stock rows once per query and sort only the matches. Startup still pays for the import.

## Assumptions

- “Available” means `stock > 0` in the loaded catalog, not a live guarantee. “Is this available in XL?” needs a product reference; there is no prior turn to resolve it.
- Structured fields win. An explicit title such as `Cotton Straight Kurta - Maroon - L` can fill missing fields. `W32` proves waist, not inseam. Unknown decoration cannot prove “not embroidered.”
- `Under` and `below` exclude the limit; `up to` and both ends of `between` include it. Explicit cotton or linen blends count for a generic cotton or linen request. “Cheapest” sorts by price without inventing a budget.
- Wedding and “not too flashy” influence ranking, not eligibility. I would confirm whether the store wants any decoration excluded for “not flashy” and whether to cap results. The CLI currently prints every match.

## Entities and data model

| Object | Role |
| --- | --- |
| Catalog product | Source JSON record with a title, category, attributes, and one or more variants. Product fields are copied onto variant rows rather than stored in a separate table. |
| `Variant` | JPA row with product ID, SKU, normalized attributes and options, selling price, and stock. H2 uses a generated row ID. The CLI and eval use `(productId, sku)` because SKUs repeat across products. |
| `ProductQuery` | Per-message filters, price bounds with inclusivity, ranking preferences, and any unsupported text. Missing bounds are distinct from zero. |
| `HelpSection` | In-memory record with article ID, title, section heading, URL, version, and source text. |

## Core flows

1. **Startup:** `CatalogLoader` imports flattened rows into H2. `ProductSearchService` reads the in-stock rows once before the CLI or eval runs. `HelpArticleLoader` loads only sections from articles marked `current` when `HelpService` is initialized.
2. **Product search:** `ShoppingAssistant` routes help first and checks for a missing product reference. `ProductQueryParser` normalizes the remaining product request and extracts constraints in order, consuming negation before decoration and category before an implied trouser waist. It flags unrecognized text rather than dropping it. The search checks every hard filter per row, then sorts by any style score, then by price if requested, with SKU and product ID as tie-breakers.
3. **Help:** `HelpService` maps wording to a topic and selects sections by article ID and heading. It returns the section text and its citation, or abstains if the evidence is missing. For example, HC-014 v3 gives a 10-day return window; superseded HC-009 is not loaded.
4. **Evaluation:** `EvaluationRunner` sends shopper messages through the same facade as the CLI. `CatalogOracle` reads raw JSON independently of the parser, H2, and search service. The runner compares returned variant IDs, prices, and stock against the oracle data and checks help against hand-checked policy cases.

## Design patterns used

- **Facade:** `ShoppingAssistant` gives both the CLI and eval one entry point for routing and answering messages.
- **Repository:** `VariantRepository` owns persistence access. Embedded H2 gives a reproducible import without a separate database server. A startup snapshot removes repeated JPA reads without adding an index or a second matching implementation.
- **Ordered pipeline:** `ProductQueryParser` uses named stages that consume recognized text and accumulate filters. Rules are easy to inspect and need no model provider; they cover less wording than a model would.
- **Ranking strategy:** Composed Java `Comparator`s change ordering without changing eligibility. No separate strategy framework is needed.
- **Builder:** Lombok's `@Builder` names the fields when constructing `CatalogOracle.Row`, avoiding positional arguments for similar fields in the eval.

## Trade-offs and limits

The cost of requiring evidence is that a sparse record can be omitted even when the real item fits. That is the trade-off I am least happy with, but it is safer than promising the wrong size or price. Rule-based help keeps facts tied to exact sources, but paraphrases and compound questions can miss or get only a related section. Typos, Hinglish, multi-turn context, and live inventory are out of scope. Changed bundled data takes effect on the next launch with the updated bundle. The eval is mostly templated, so I would monitor wrong variants, incorrect prices or stock, and bad citations first, then false no-matches and parser refusals.
