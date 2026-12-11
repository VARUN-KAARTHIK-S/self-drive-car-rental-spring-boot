package com.selfdriving.server.controller;

import com.selfdriving.server.dto.RagAnswerResponse;
import com.selfdriving.server.dto.RagQueryRequest;
import com.selfdriving.server.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {
    private final RagService ragService;

    @PostMapping("/index")
    public ResponseEntity<Map<String, Integer>> indexDocuments() {
        return ResponseEntity.ok(ragService.indexAvailableData());
    }

    @PostMapping("/query")
    public ResponseEntity<RagAnswerResponse> query(@RequestBody RagQueryRequest request) {
        return ResponseEntity.ok(ragService.query(request.getQuestion()));
    }
}
