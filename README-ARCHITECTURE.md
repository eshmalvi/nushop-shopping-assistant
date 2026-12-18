# NuShop Architecture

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

- Startup prepares the data before the CLI or eval handles messages. Product search reads the process-local snapshot, not H2 on each request. Help retrieval reads the loaded sections, not a remote site.
- The response paths return through `ShoppingAssistant`. `--message` prints the answer; `--parse` stops after interpretation and prints the intent, filters, and preferences where applicable. A product answer starts with the understood filters and lists five variants unless `--all` is passed.
- `--eval` compares those same assistant answers with exact catalog matches computed from the raw rows and hand-checked policy expectations.

See [technical decisions](DECISIONS.md) for assumptions and trade-offs, or the [main README](README.md) for run commands.
