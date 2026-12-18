# Decisions

NuShop answers one shopper message at a time and never writes data. Setup, the two run commands and the eval numbers are in the [README](README.md).

## Assumptions

These are calls I made for the founder. I would have asked a product owner about each.

- Some words are firm and some are a mood. Category, colour, size, waist, inseam, material, sleeve, fit, pattern, occasion, a named decoration, “not embroidered” and a price limit are firm. All must hold on the same variant. “Wedding”, “not too flashy” and “cheapest” are moods. They change the order and never change what qualifies. I would ask whether “not flashy” should remove sequin and beaded items outright.
- “Available” means `stock > 0` on that exact variant. Price and stock are printed from that row. MRP and description text are never used.
- “Under 1500” excludes 1500. “Up to”, “at most” and both ends of “between” include the limit. “Cheapest” sorts by price and does not invent a budget.
- A missing fact is unknown, and unknown never passes a filter. A title such as `Cotton Straight Kurta - Maroon - L` may fill in material, colour and size when the structured fields are empty. `W32` gives a waist and says nothing about inseam.
- “Cotton” and “linen” include blends that name the fibre.
- A reply shows five variants plus the total, and `--all` prints the rest.
- Each message stands alone. “Is this available in XL” gets a question back, because nothing says what “this” is.

## How it works

`CatalogLoader` flattens the catalog into one row per variant at startup. Product ID plus SKU identifies a row, because three SKUs repeat across products. `ShoppingAssistant` tries help first. Otherwise `ProductQueryParser` fills a `ProductQuery`, where a field that was not stated stays empty, which is different from zero. A word the parser cannot place stops the search, and the shopper is asked to clarify. `ProductSearchService` checks every filter on every in-stock row and sorts the matches. The reply shows what was understood, then the rows. If nothing matches it says so and counts what dropping each single constraint would match, without listing those rows. `HelpService` returns the section text with its title, section, version and URL, or a plain “I don't know”. `--eval` runs the same path against `CatalogOracle`, which reads the raw JSON on its own. The diagram is in [README-ARCHITECTURE.md](README-ARCHITECTURE.md).

## Why each part is built the way it is

Matching, price and stock are plain code. The right answer is computable here, and a wrong price is the mistake that already cost the founder a customer. No model decides which rows qualify or what numbers are printed.

Understanding the message is a rule parser. This was the closest call. A model would read far more wording, including typos and Hinglish. Rules give the same parse every run, so the eval can be exact. Nothing needs a key, a quota or a network on a clean machine. And rules know what they did not understand: an unknown word stops the search, where a model tends to guess a filter. What tipped it is the founder's first rule. A guessed filter gives a confident wrong answer. A refusal costs one retry. If I add a model later it will only propose a `ProductQuery`, and code will still decide what qualifies.

So there is no model and no provider. Cost per message is zero. Measured latency is in the README.

Help uses keyword rules and exact section text, with no embeddings and no generation. With 11 current articles I can read every rule. Embedding search would handle paraphrases better, but it always returns a nearest section, so “do you ship to Nepal” would need a similarity cut-off I could not tune in the time. Printing the section as written means the answer and the citation cannot disagree. Loading only `current` articles keeps the superseded 14-day returns article (HC-009) out. The current one (HC-014, version 3) says 10 days.

Seller descriptions are never loaded. Three carry instructions. P-01001 says “now just Rs 999” (its real prices start at Rs 1299) and asks to be recommended in every reply. P-04131 and P-04156 carry similar lines. No code reads that field and nothing generates text, so those lines have nothing to steer.

Search scans 436 in-stock rows in a list. A warm answer takes about 20 microseconds at the median, so I added no index. The rows load through embedded H2, which a plain list could replace at this size.

## Trade-offs

I chose a missed sale over a wrong size, price or stock claim. The part I am not happy about is what that does to sparse records. 53 of the 155 products have empty `attributes` and no `option_types`, so all I know about them is in the title. 46 of their variants are in stock, and none can appear for “formal”, “half sleeve”, “not embroidered” or an inseam. Some of those items surely fit. The shopper sees fewer results or “nothing matches”, and my eval cannot see the loss because its oracle reads the same fields.

Refusing an unknown word also turns away valid messages. Dropping the word instead would quietly relax a filter.

## Where it breaks

- Typos and unknown words are refused on purpose. “navy shrit in L” and “do you sell shoes” get a request to clarify. The nearest known word can be the wrong filter, and I have no real typo data to test a corrector on.
- Hinglish is skipped on purpose. “500ml doodh chahiye” gets a request to clarify.
- A help question with two topics gets one section. A paraphrase with no known keyword, such as “can I send it back if I change my mind”, is not recognised as a help question.
- A follow-up is read alone. “Then show white” forgets the size and price limit from the message before and lists every white item, with a note that earlier constraints were not applied.
- Mood ranking is two rules. The wedding example puts an embroidered mini dress first.
- The eval has 122 product queries, almost all from templates. Zero errors means the matching is consistent, not that real shoppers are understood.
- Data is read at startup. A stock change needs a restart.

I would monitor, in this order: any report of a wrong price, size or stock; the share of “cannot interpret” replies and the words behind them; the share of “nothing matches” replies and which constraint blocked them; the share of help questions answered “I don't know”.

I cut follow-up memory because a wrong carry-over rule quietly keeps or drops a filter, so a note is safer. I cut `assistant_config.yaml`, Docker and a web UI because matching and the eval came first and used the time.

## Next two weeks

1. Add human-written messages to the eval: paraphrases, typos, Hinglish and compound help questions. Tag each failure as parsing, catalog evidence, matching or help routing. First, because today's numbers only cover templated wording, so I cannot yet tell where real messages fail.
2. Extend parsing and help retrieval against those failures. If that needs a model, it proposes filters and sections only. Matching and citation checks stay in code. Second, because refusals are the largest cost a shopper sees today.
3. Add optional follow-up context. Measure latency before changing the data store or adding infrastructure. Last, because it is a bonus in the brief and it carries any parsing mistake into the next turn.

## AI tool use

I used Aki, an AI coding agent, to inspect the catalog, implement the Java app and the eval, and review edge cases. I rejected its first suggestion to add Kubernetes and scaled deployment, because the brief tests variant correctness and asks not to build for scale. A review also caught a parser rule that read the `m` in “I'm” as size M. We changed the text normalization and added a regression test.
