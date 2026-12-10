# joke-teller-services

Shared Java library module used by the HTTP application and the scheduled sender. It contains joke and riddle agents, service-layer logic, subscriber and admin account operations, JPA entities, and repositories.

This module does not start an HTTP server and exposes no cURL-callable endpoints. Its consumers are `joke-teller-app` and `joke-teller-sender`.

Build it from the repository root (Maven also builds required modules):

```bash
mvn -pl joke-teller-services -am package
```

Configuration is supplied by the consuming application. `JOKE_TELLER_AGENT` selects the generation provider (`CHATGPT` by default, or `GEMINI`); configure the matching `OPENAI_API_KEY` or `GEMINI_API_KEY`. Generated joke history stores the provider source. Persistence uses the consumer's `spring.datasource.*` configuration. See the [root README](../README.md) for the architecture and API routes.
