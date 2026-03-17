package com.elecapp.appr.service;

import com.elecapp.appr.domain.ApprDocument;
import com.elecapp.appr.domain.ApprStatus;
import com.elecapp.appr.repository.ApprDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import java.time.LocalDateTime;
//import java.util.Date; 
import java.util.List;

@Service
public class ApprDocumentService {

    private final ApprDocumentRepository apprDocumentRepository;

    public ApprDocumentService(ApprDocumentRepository apprDocumentRepository) {
        this.apprDocumentRepository = apprDocumentRepository;
    }

   @Transactional
    public ApprDocument createDraft(String writerId) {
        ApprDocument doc = new ApprDocument();

        doc.setWriterId(writerId);
        doc.setTitle("제목 없음");
        doc.setContent("");     
        doc.setStatus(ApprStatus.DRAFT);
        doc.setCurrentStep(1);

        return apprDocumentRepository.save(doc);
    }




    @Transactional
    public void saveDraft(ApprDocument doc) {
        ApprDocument existingDoc = apprDocumentRepository.findById(doc.getId())
            .orElseThrow(() ->
                new IllegalArgumentException("문서를 찾을 수 없습니다: " + doc.getId())
            );

        existingDoc.setTitle(
            doc.getTitle() != null ? doc.getTitle() : "제목 없음"
        );

        existingDoc.setContent(
            doc.getContent() != null ? doc.getContent() : ""
        );

        existingDoc.setStatus(ApprStatus.DRAFT);
    }


    @Transactional
    public void updateDocumentContent(ApprDocument doc) {
        ApprDocument existingDoc = apprDocumentRepository.findById(doc.getId())
            .orElseThrow(() -> new IllegalArgumentException("문서를 찾을 수 없습니다: " + doc.getId()));
        
        existingDoc.setTitle(doc.getTitle());
        existingDoc.setContent(doc.getContent());
        apprDocumentRepository.save(existingDoc);
    }

    public ApprDocument getDocumentById(Long documentId) {
        return apprDocumentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("문서를 찾을 수 없습니다: " + documentId));
    }

    public List<ApprDocument> findMyDocumentsByStatus(String userId, ApprStatus status) {
        // 수정: findByDrafterIdAndStatus -> findByWriterIdAndStatusOrderByCreatedAtDesc
        // (사용자님의 Repository에서 findByWriterIdAndStatusOrderByCreatedAtDesc를 사용했으므로)
        return apprDocumentRepository.findByWriterIdAndStatusOrderByCreatedAtDesc(userId, status);
    }
}