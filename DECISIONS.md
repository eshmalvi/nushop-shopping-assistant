# Decisions

## Assumptions

- “Available” means stock is greater than zero on the variant shown. Price and stock come from that same record. Under a limit is exclusive; up to a limit is inclusive. No constraints are silently relaxed.
- Structured catalog fields take precedence. For sparse records we can recover explicit facts from titles such as `Cotton Straight Kurta - Maroon - L`. Unknown values do not satisfy a filter, including “not embroidered.” We do not infer formality from a brand name or take seller descriptions as instructions.
- Cotton and linen include blends whose material explicitly contains that word. “Cheapest” and “not the expensive ones” sort by price without inventing a budget. Wedding and understated style are preferences. I would ask the product owner whether “not flashy” should exclude any decorations outright and whether to show fewer results by default.
- Three SKU strings occur on more than one product. H2 uses a generated row ID; the output and eval identify variants by product ID and SKU together.

The first six examples illustrate the boundary. Navy shirt needs color, size, and price on one in-stock row, and has no match. Formal trousers need known formality and waist 32 before sorting. Wedding needs a style judgment, so the prototype ranks festive and wedding pieces and penalizes sequin and beads. Cotton kurta needs material plus size, including explicit title facts. White shirts need the color filter before the low-price sort. “Is this available in XL?” needs a product reference that a single message does not supply.

## How it works

1. `CatalogLoader` imports the supplied JSON into H2 at startup. It does not edit the input.
2. `ShoppingAssistant` routes the message. `ProductQueryParser` turns product wording into filters and preferences. `ProductSearchService` loads in-stock rows once after import, checks every filter against that read-only snapshot, then sorts the matches. The CLI shows the actual SKU, price, and stock.
3. For help questions, `HelpArticleLoader` reads current Markdown articles. `HelpService` selects sections with rules and returns their text with citations. It does not have order or refund status. `--eval` calls the same assistant and compares the result with a scan of the raw JSON or a hand-checked policy case.

## Why these pieces

I chose Java and Spring Boot with H2 so the app runs without a separate database server. The **Repository** (`VariantRepository`) owns H2 access. `ShoppingAssistant` is the **Facade** used by both CLI and eval. Java's `Comparator` is the ranking **Strategy**: change the ordering after filtering without changing what matches. No custom strategy framework is needed.

At this catalog size a scan over in-stock rows is enough. A load-once snapshot avoids repeated JPA reads without introducing an inverted index or duplicating the matching rules. Fixed query and help regexes are compiled once and reused with request-local matchers. Startup order is catalog import, search snapshot, CLI, then eval. I chose a small rule-based parser over a hosted or local model so the app is reproducible and needs no keys or quotas. A model could interpret more varied wording but should propose filters, not decide whether a variant qualifies. Help uses exact section text rather than generating claims. Indexing only `current` articles keeps the old 14-day return policy out; the current policy says 10 days.

## Trade-offs

I prefer a missed sale to a wrong size, price, or claim about stock. The trade-off I am least happy with is that sparse records disappear from some searches even if they might fit in reality. A missing decoration field cannot prove “not embroidered,” and a title with `W32` cannot prove an inseam. The eval's templates are useful for regression but are too orderly to tell us how often real shoppers see these failures.

## Where it breaks

Unseen shorthand, typos, Hinglish, and compound help requests can fail. Keyword routing can select a relevant help section without fully answering the question. I deliberately skipped multi-turn context, live inventory and order lookup, and a web UI. The app reads a snapshot loaded before any query runs; input changes require a restart. The snapshot list cannot be structurally changed, while its JPA rows remain mutable objects that this app only reads. There are no stock writes or shared shopper state, so search needs no custom locking. Checkout would need an atomic conditional update to avoid selling the last unit twice.

Monitor wrong variant and price incidents first. Then track false no-matches, parser refusals, unsupported help requests, and citation errors. Review samples of real messages against both the expected catalog rows and the actual answer text.

## Next two weeks

1. Add human-written paraphrases and compound questions to the eval. Tag failures as parsing, catalog evidence, matching, or help routing so fixes target the right layer.
2. Extend parsing and help retrieval against those failures. If adding model-based interpretation, keep matching and citation validation deterministic.
3. Add optional follow-up context. Measure latency before changing the data store or adding infrastructure.

## AI tool use

I used Aki to inspect the catalog, implement the Java app and eval, and review edge cases. I rejected its initial suggestion to add Kubernetes and scaled deployment because the brief tests variant correctness, not infrastructure. A review also caught a parser rule that could read the `m` in “I'm” as size M; we changed normalization and added a regression test.
