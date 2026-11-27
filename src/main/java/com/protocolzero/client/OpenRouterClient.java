package com.protocolzero.client;

import com.protocolzero.exception.ApiException;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenRouterClient {

    private static final String URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String MODEL = "nvidia/nemotron-3.5-lightning:free";

    private final String apiKey;
    private final RestClient restClient;

    public OpenRouterClient() {
        String key = System.getenv("OPENROUTER_API_KEY");
        this.apiKey = key == null ? "" : key;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(60_000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public String ask(String prompt) {
        try {
            Map<String, Object> request = Map.of(
                    "model", MODEL,
                    "messages", List.of(Map.of("role", "user", "content", prompt))
            );

            Map<?, ?> response = restClient.post()
                    .uri(URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> choice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) choice.get("message");
            return ((String) message.get("content")).trim();
        } catch (Exception exception) {
            throw new ApiException("AI provider unavailable. Please retry.", 502);
        }
    }
}
