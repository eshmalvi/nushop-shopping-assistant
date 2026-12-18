# Decisions

## Assumptions

- A product query shows only variants with stock above zero. Price and stock come from the same catalog variant. `under` means strictly less than the stated price; `up to` includes it.
- Unknown is not a match for a hard filter. When a title explicitly contains a colour, size, waist, category or material, we use it for the legacy rows. This loses possible matches with missing data, but avoids claiming an unverified size or material.
- A generic cotton or linen request includes variants whose material explicitly contains that word, including blends. “Wedding” and “not too flashy” are ranking preferences. “Not the expensive ones” sorts by price, without inventing a budget. These choices should be confirmed with a product owner.
- The catalog contains repeated SKU strings across products. H2 uses a generated ID and output includes product ID plus SKU.

## How it works

At startup `CatalogLoader` reads the unchanged JSON into in-memory H2. `ShoppingAssistant` routes a message. Product messages go to a rule-based parser, then `ProductSearchService` checks each in-stock variant with ordinary Java conditions. Ranking happens after filtering. Policy messages go to `HelpService`, which reads current Markdown articles and returns the relevant section text and its source. The CLI and evaluation use the same assistant entry point.

## Why these pieces

I chose Spring Boot and Spring Data JPA because they are familiar and H2 runs without a separate server. The repository supplies in-stock rows; a Java loop makes the checks visible. The catalog is small, so a vector database or a search engine is unnecessary. I used rules rather than a model: this needs no key, makes failures repeatable, and avoids letting generated text decide prices or product matches. The cost is limited language coverage. The help service uses direct section text, not generated policy claims. `ShoppingAssistant` is a small facade; `Comparator` handles ordering.

## Trade-offs and failures

The main trade-off I am unhappy with is rejecting legitimate requests that contain words the parser does not understand. This protects against dropping a constraint, but it reduces useful answers. The help router is keyword-based and can pick a related section that does not fully answer a complex question. Section links are derived from headings; the synthetic URLs have not been verified as live. The evaluation is limited to one generated product-query shape and six help cases. It should not be taken as proof of general accuracy.

The seller-written description is not sent to a model and does not set ranking. There is no conversation state, typo correction, Hinglish, real-time order lookup, checkout, or stock reservation. Services keep no shopper-specific state. H2 is loaded once at startup; no custom locks are needed for read-only search. In production, checkout would need an atomic stock update.

Monitor wrong variant/price incidents first, followed by parser refusals, false-empty searches, unsupported help questions, incorrect citations, and response time. Validate these with sampled real messages and human review, not only generated examples.

## Next two weeks

1. Broaden the independent eval to more categories, price boundaries, negative constraints, paraphrases, stale-policy conflicts, and ambiguous help questions.
2. Improve message understanding and help retrieval with a model or stronger parser, while keeping variant checks deterministic and refusing unsupported constraints.
3. Add optional multi-turn context and measure latency and model cost. Revisit persistent inventory only if the product needs live stock.

## AI tool use

Aki was used to inspect the assignment, propose the architecture, write code and tests, and review edge cases. It initially proposed TypeScript and Kubernetes scaling. I chose Java/Spring Boot and left scaling out because the brief prioritizes variant correctness and explicitly says not to spend time on deployment or scaling. A separate review found that contractions could be interpreted as a size; the parser was changed to avoid that failure.
