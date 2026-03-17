package com.elecapp.appr.repository;

import com.elecapp.appr.domain.ApprDocument;
import com.elecapp.appr.domain.ApprStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprDocumentRepository extends JpaRepository<ApprDocument, Long> {

    List<ApprDocument> findByWriterIdAndStatusOrderByCreatedAtDesc(
            String writerId, ApprStatus status
    );

    List<ApprDocument> findByWriterIdOrderByCreatedAtDesc(String writerId);

    long countByWriterIdAndStatus(String writerId, ApprStatus status);
}
