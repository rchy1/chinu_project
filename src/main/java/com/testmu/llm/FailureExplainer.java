package com.testmu.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;

public class FailureExplainer {
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String explain(String context) throws IOException {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            return "OpenAI API key missing. Context:\n" + context;
        }

        String prompt = "You are a QA failure analyst. Explain the failure and suggest a likely fix. Return plain text only.\n\nContext:\n" + context;
        String json = "{\"model\":\"gpt-4.1-mini\",\"input\":\"" + prompt.replace("\n", "\\n").replace("\"", "\\\"") + "\",\"max_output_tokens\":300}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/responses")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseText = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                return "LLM call failed: " + responseText;
            }
            JsonNode root = mapper.readTree(responseText);
            JsonNode outputText = root.path("output_text");
            return outputText.isMissingNode() || outputText.asText().isBlank() ? "No explanation returned." : outputText.asText();
        }
    }
}
