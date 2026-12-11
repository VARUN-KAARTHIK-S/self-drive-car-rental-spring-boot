package com.selfdriving.server.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.selfdriving.server.dto.RagAnswerResponse;
import com.selfdriving.server.dto.RagSource;
import com.selfdriving.server.model.Car;
import com.selfdriving.server.model.RagDocument;
import com.selfdriving.server.repository.CarRepository;
import com.selfdriving.server.repository.RagDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService {
    private final RagDocumentRepository documentRepository;
    private final CarRepository carRepository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${rag.ollama.url}")
    private String ollamaUrl;

    @Value("${rag.embedding.model:nomic-embed-text}")
    private String embeddingModel;

    @Value("${rag.chat.model:llama3.2}")
    private String chatModel;

    @Transactional
    public Map<String, Integer> indexAvailableData() {
        documentRepository.deleteBySourceType("CAR");
        documentRepository.deleteBySourceType("POLICY");

        int indexed = 0;
        for (Car car : carRepository.findAll()) {
            String content = "Car listing: " + car.getBrand() + " " + car.getModel()
                    + ", year " + car.getYear()
                    + ", fuel " + car.getFuelType()
                    + ", location " + car.getLocation()
                    + ", daily rate " + car.getDailyRate()
                    + ", kilometre rate " + car.getKmRate()
                    + ", allowed kilometres " + car.getAllowedKm()
                    + ", status " + car.getStatus()
                    + ", T-board " + Boolean.TRUE.equals(car.getIsTBoard())
                    + ", car ID " + car.getId() + ".";
            saveDocument("CAR", String.valueOf(car.getId()), content);
            indexed++;
        }

        List<String> policies = List.of(
                "Booking policy: Create a booking by selecting a car, start date and time, return date and time, and estimated kilometres.",
                "Cancellation policy: A booked rental can be cancelled by the customer before it is completed.",
                "Completion policy: A rental becomes completed after the booking is marked complete by an administrator or partner.",
                "Availability policy: Only cars with status Available can be offered for a new booking.",
                "Approval policy: Newly submitted cars begin with Pending status and must be approved before they become Available."
        );
        for (int i = 0; i < policies.size(); i++) {
            saveDocument("POLICY", String.valueOf(i + 1), policies.get(i));
            indexed++;
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("indexed", indexed);
        return result;
    }

    private void saveDocument(String sourceType, String sourceId, String content) {
        List<Double> embedding = embed(content);
        RagDocument document = RagDocument.builder()
                .sourceType(sourceType)
                .sourceId(sourceId)
                .content(content)
                .embedding(toJson(embedding))
                .build();
        documentRepository.save(document);
    }

    public RagAnswerResponse query(String question) {
        if (question == null || question.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question is required");
        }
        if (documentRepository.count() == 0) {
            indexAvailableData();
        }

        List<Double> questionEmbedding = embed(question);
        List<ScoredDocument> matches = documentRepository.findAll().stream()
                .map(document -> new ScoredDocument(
                        document,
                        cosineSimilarity(questionEmbedding, fromJson(document.getEmbedding()))
                ))
                .sorted((left, right) -> Double.compare(right.score(), left.score()))
                .limit(5)
                .collect(Collectors.toList());

        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No indexed documents are available");
        }

        String context = matches.stream()
                .map(match -> match.document().getContent())
                .collect(Collectors.joining("\n"));
        List<RagSource> sources = matches.stream()
                .map(match -> RagSource.builder()
                        .type(match.document().getSourceType())
                        .id(match.document().getSourceId())
                        .build())
                .distinct()
                .collect(Collectors.toList());

        String prompt = "Answer only from the context below. "
                + "If the context does not contain the answer, say that it is not available.\n\n"
                + "Context:\n" + context + "\n\nQuestion:\n" + question;
        String answer = chat(prompt);
        return RagAnswerResponse.builder()
                .answer(answer)
                .sources(sources)
                .build();
    }

    private List<Double> embed(String text) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", embeddingModel);
        request.put("input", text);
        try {
            JsonNode response = restTemplate.postForObject(
                    ollamaUrl + "/api/embed",
                    jsonEntity(request),
                    JsonNode.class
            );
            if (response != null && response.has("embeddings")
                    && response.get("embeddings").isArray()
                    && !response.get("embeddings").isEmpty()) {
                return objectMapper.convertValue(
                        response.get("embeddings").get(0),
                        new TypeReference<List<Double>>() {}
                );
            }

            response = restTemplate.postForObject(
                    ollamaUrl + "/api/embeddings",
                    jsonEntity(Map.of("model", embeddingModel, "prompt", text)),
                    JsonNode.class
            );
            if (response != null && response.has("embedding")) {
                return objectMapper.convertValue(
                        response.get("embedding"),
                        new TypeReference<List<Double>>() {}
                );
            }
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "RAG provider unavailable. Start Ollama and pull " + embeddingModel + ".",
                    exception
            );
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Embedding provider returned an invalid response");
    }

    private String chat(String prompt) {
        Map<String, Object> message = Map.of("role", "user", "content", prompt);
        Map<String, Object> request = new HashMap<>();
        request.put("model", chatModel);
        request.put("messages", List.of(message));
        request.put("stream", false);
        try {
            JsonNode response = restTemplate.postForObject(
                    ollamaUrl + "/api/chat",
                    jsonEntity(request),
                    JsonNode.class
            );
            if (response != null && response.has("message")
                    && response.get("message").has("content")) {
                return response.get("message").get("content").asText();
            }
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "RAG provider unavailable. Start Ollama and pull " + chatModel + ".",
                    exception
            );
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Chat provider returned an invalid response");
    }

    private HttpEntity<Map<String, Object>> jsonEntity(Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private String toJson(List<Double> embedding) {
        try {
            return objectMapper.writeValueAsString(embedding);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize embedding", exception);
        }
    }

    private List<Double> fromJson(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Double>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not deserialize embedding", exception);
        }
    }

    static double cosineSimilarity(List<Double> left, List<Double> right) {
        if (left == null || right == null || left.isEmpty() || left.size() != right.size()) {
            return -1.0;
        }
        double dot = 0.0;
        double leftLength = 0.0;
        double rightLength = 0.0;
        for (int i = 0; i < left.size(); i++) {
            dot += left.get(i) * right.get(i);
            leftLength += left.get(i) * left.get(i);
            rightLength += right.get(i) * right.get(i);
        }
        if (leftLength == 0.0 || rightLength == 0.0) {
            return -1.0;
        }
        return dot / (Math.sqrt(leftLength) * Math.sqrt(rightLength));
    }

    private record ScoredDocument(RagDocument document, double score) {}
}
