
package com.stockloop.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

@Service
public class AdaptionAiService {

    private final RestClient restClient;

    @Value("${adaption.api.url}")
    private String apiUrl;

    @Value("${adaption.api.key}")
    private String apiKey;

    @Value("${adaption.api.model}")
    private String model;

    public AdaptionAiService() {
        this.restClient = RestClient.create();
    }


public String generateResponse(String instructions, String input) {

    if (apiKey == null || apiKey.isBlank()) {
        throw new IllegalStateException("Adaption API key is missing");
    }

    Map<String, Object> request = Map.of(
    	    "model", model,
    	    "instructions",
    	    "You are StockLoop AI. Analyze inventory facts and give "
    	    + "a concise practical recommendation in plain English. "
    	    + "Do not reveal reasoning. Return only the final answer.\n\n"
    	    + instructions,
    	    "input", input,
    	    "max_output_tokens", 3000,
    	    "temperature", 0.2
    	);

    JsonNode response = restClient.post()
            .uri(apiUrl)
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + apiKey)
            .body(request)
            .retrieve()
            .body(JsonNode.class);

    if (response == null) {
        throw new IllegalStateException("Empty response from Adaption AI");
    }

    System.out.println("ADAPTION RAW RESPONSE:");
    System.out.println(response.toPrettyString());

    // First: Check top-level output_text.
    JsonNode outputText = response.get("output_text");

    if (outputText != null && !outputText.isNull()) {
        String text = outputText.asText().trim();

        if (!text.isBlank()) {
            return text;
        }
    }

    // Second: Extract text from output array.
    JsonNode output = response.get("output");

    if (output != null && output.isArray()) {

        StringBuilder result = new StringBuilder();

        for (JsonNode item : output) {

            JsonNode content = item.get("content");

            if (content != null && content.isArray()) {

                for (JsonNode part : content) {

                    String type = part.path("type").asText();

                    if ("output_text".equals(type)
                            || "text".equals(type)) {

                        String text = part.path("text").asText("");

                        if (!text.isBlank()) {
                            result.append(text).append("\n");
                        }
                    }
                }
            }
        }

        if (!result.toString().isBlank()) {
            return result.toString().trim();
        }
    }

    // Provide useful diagnostic information.
    String status = response.path("status").asText("unknown");

    String reason = response
            .path("incomplete_details")
            .path("reason")
            .asText("No final text returned");

    throw new IllegalStateException(
            "Adaption AI returned no usable text. Status: "
                    + status + ", Reason: " + reason
    );
}


    public String testConnection() {

        return generateResponse(
                "You are StockLoop AI, an intelligent inventory rescue assistant. "
                + "Respond clearly and professionally.",
                "Introduce yourself as StockLoop AI in two sentences. "
                + "Explain how you help local grocery shops reduce inventory waste."
        );
    }
    public String getModelName() {
        return model;
    }
}
