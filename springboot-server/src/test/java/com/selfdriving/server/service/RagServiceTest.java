package com.selfdriving.server.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RagServiceTest {
    @Test
    void cosineSimilarityReturnsOneForMatchingVectors() {
        double score = RagService.cosineSimilarity(
                List.of(1.0, 2.0, 3.0),
                List.of(1.0, 2.0, 3.0)
        );

        assertEquals(1.0, score, 0.000001);
    }

    @Test
    void cosineSimilarityReturnsMinusOneForDifferentDimensions() {
        double score = RagService.cosineSimilarity(
                List.of(1.0, 0.0),
                List.of(1.0, 0.0, 0.0)
        );

        assertTrue(score < 0.0);
    }
}
