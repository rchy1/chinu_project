# testmu-sdet1

This project is a Java Selenium + TestNG scaffold for the TestMu AI QA task.

## What is included
- Java + Maven project structure under src/main/java and src/test/java
- Selenium browser tests for Login and Dashboard
- A simple HTTP-based API smoke test
- A real OpenAI-backed failure explainer in Java

## How to run
1. Start the mock TestMu server from the project source if needed.
2. Export your OpenAI API key:
   ```bash
   export OPENAI_API_KEY=your_key_here
   ```
3. Run the suite:
   ```bash
   mvn test
   ```

## Notes
- The implementation uses Java only and does not depend on JavaScript/TypeScript execution.
- The LLM integration is wired into the test flow via FailureExplainer.

## GitHub repository setup
1. Initialize a local Git repository if needed:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   ```
2. Create a new repository on GitHub.
3. Connect the remote and push your branch:
   ```bash
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git branch -M main
   git push -u origin main
   ```