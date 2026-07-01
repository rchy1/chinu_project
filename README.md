# testmu-sdet1-yourname

A Playwright-based test scaffold for TestMu AI covering Login, Dashboard, and API validation.

## What is included

- `src/app.ts`: Minimal Express app with login, dashboard, and REST API endpoints.
- `tests/`: Playwright tests for UI and API coverage.
- `src/llm.ts`: OpenAI integration to explain failures when tests fail.
- `prompts.md`: raw prompt history used for generating test cases.
- `ai-usage-log.md`: audit log of AI tools used during development.

## Setup

1. Install dependencies:
   ```bash
   npm install
   ```
2. Start the demo server:
   ```bash
   npm run build
   npm start
   ```
3. Run tests:
   ```bash
   npm test
   ```

## LLM integration

When a Playwright test fails, the `afterEach` hook in `tests/base.spec.ts` sends the captured failure context to OpenAI and logs a plain-English explanation.

## Next with more time

- Add real browser-based page interactions for dashboard widgets and filters.
- Persist test session state and mock external API failure scenarios.
- Add a Flaky Test Reporter mode and a CI-friendly JSON report.
