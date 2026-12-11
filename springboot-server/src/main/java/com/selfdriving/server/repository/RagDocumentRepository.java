package com.selfdriving.server.repository;

import com.selfdriving.server.model.RagDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RagDocumentRepository extends JpaRepository<RagDocument, Long> {
    void deleteBySourceTypeAndSourceId(String sourceType, String sourceId);
    void deleteBySourceType(String sourceType);
}
