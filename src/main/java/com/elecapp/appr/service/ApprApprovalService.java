package com.elecapp.appr.service;

import com.elecapp.appr.domain.ApprDocument;
import com.elecapp.appr.domain.ApprLine;
import com.elecapp.appr.domain.ApprLineStatus;
import com.elecapp.appr.domain.ApprStatus;
import com.elecapp.appr.repository.ApprDocumentRepository;
import com.elecapp.appr.repository.ApprLineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ApprApprovalService {

    private final ApprLineRepository apprLineRepository;
    private final ApprDocumentRepository apprDocumentRepository;

    // ===============================
    // 결재선 타입 상수 (절대 문자열 직접 비교 금지)
    // ===============================
    private static final String APPROVER = "APPROVER";
    private static final String REFERRER = "REFERRER";
    private static final String COLLABORATOR = "COLLABORATOR";

    public ApprApprovalService(
            ApprLineRepository apprLineRepository,
            ApprDocumentRepository apprDocumentRepository
    ) {
        this.apprLineRepository = apprLineRepository;
        this.apprDocumentRepository = apprDocumentRepository;
    }

    // ====================================================================
    // 조회
    // ====================================================================

    public List<ApprLine> getLines(Long documentId) {
        return apprLineRepository.findByDocumentIdOrderByStepNoAsc(documentId);
    }

    public ApprLine getLineById(Long lineId) {
        return apprLineRepository.findById(lineId)
                .orElseThrow(() -> new IllegalArgumentException("결재선 ID 없음: " + lineId));
    }

    public Long getDocumentIdByLineId(Long lineId) {
        return getLineById(lineId).getDocumentId();
    }

    public Optional<ApprLine> findMyPendingLine(Long documentId, String approverId) {
        return apprLineRepository.findByDocumentIdAndApproverIdAndStatusIn(
                documentId,
                approverId,
                Set.of(
                        ApprLineStatus.PENDING,
                        ApprLineStatus.COLLAB_PENDING
                )
        );
    }

    // ====================================================================
    // 문서 상신
    // ====================================================================

    @Transactional
    public void submitWithFullLine(Long documentId, List<ApprLine> lines) {

        ApprDocument doc = apprDocumentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("문서 없음: " + documentId));

        // 문서 상태 변경
        doc.setStatus(ApprStatus.IN_PROGRESS);
        doc.setSubmittedAt(new Date());
        apprDocumentRepository.save(doc);

        // 결재선 초기 상태 세팅
        for (ApprLine line : lines) {

            String type = line.getType();

            // REFERRER는 흐름을 막지 않음
            if (REFERRER.equals(type)) {
                line.setStatus(ApprLineStatus.WAITING);
                continue;
            }

            // stepNo 필수
            if (line.getStepNo() == null) {
                throw new IllegalStateException(
                        "stepNo 누락: approverId=" + line.getApproverId()
                );
            }

            // 첫 step만 활성화
            if (line.getStepNo() == 1) {
                if (COLLABORATOR.equals(type)) {
                    line.setStatus(ApprLineStatus.COLLAB_PENDING);
                } else {
                    line.setStatus(ApprLineStatus.PENDING);
                }
            } else {
                line.setStatus(ApprLineStatus.WAITING);
            }
        }

        apprLineRepository.saveAll(lines);
    }

    // ====================================================================
    // 결재 처리
    // ====================================================================

    @Transactional
    public void approve(Long lineId, String approverId, String comment) {
        ApprLine line = processApprovalAction(
                lineId, approverId, comment, ApprLineStatus.APPROVED
        );
        processNextStepIfReady(line.getDocumentId());
    }

    @Transactional
    public void reject(Long lineId, String approverId, String comment) {
        ApprLine line = processApprovalAction(
                lineId, approverId, comment, ApprLineStatus.REJECTED
        );

        ApprDocument doc = apprDocumentRepository.findById(line.getDocumentId())
                .orElseThrow();
        doc.setStatus(ApprStatus.REJECTED);
        apprDocumentRepository.save(doc);
    }

    private ApprLine processApprovalAction(
            Long lineId,
            String userId,
            String comment,
            ApprLineStatus newStatus
    ) {
        ApprLine line = apprLineRepository.findById(lineId)
                .orElseThrow(() -> new IllegalArgumentException("결재선 없음"));

        if (!line.getApproverId().equals(userId)) {
            throw new SecurityException("처리 권한 없음");
        }

        if (line.getStatus() != ApprLineStatus.PENDING) {
            throw new IllegalStateException("결재 대기 상태가 아님");
        }

        line.setStatus(newStatus);
        line.setCommentTxt(comment);
        line.setActedAt(new Date());
        return apprLineRepository.save(line);
    }

    // ====================================================================
    // 협조 처리
    // ====================================================================

    @Transactional
    public void completeCollaboration(Long lineId, String collaboratorId, String comment) {

        ApprLine line = apprLineRepository.findById(lineId)
                .orElseThrow(() -> new IllegalArgumentException("결재선 없음"));

        if (!line.getApproverId().equals(collaboratorId)) {
            throw new SecurityException("권한 없음");
        }

        if (line.getStatus() != ApprLineStatus.COLLAB_PENDING) {
            throw new IllegalStateException("협조 대기 상태가 아님");
        }

        line.setStatus(ApprLineStatus.COLLABORATED);
        line.setCommentTxt(comment);
        line.setActedAt(new Date());
        apprLineRepository.save(line);

        processNextStepIfReady(line.getDocumentId());
    }

    // ====================================================================
    // 참조 처리
    // ====================================================================

    @Transactional
    public void completeReference(Long lineId, String referrerId, String comment) {

        ApprLine line = apprLineRepository.findById(lineId)
                .orElseThrow(() -> new IllegalArgumentException("결재선 없음"));

        if (!line.getApproverId().equals(referrerId)) {
            throw new SecurityException("권한 없음");
        }

        if (!REFERRER.equals(line.getType())) {
            throw new IllegalStateException("참조 타입 아님");
        }

        if (line.getStatus() != ApprLineStatus.WAITING
                && line.getStatus() != ApprLineStatus.READY) {
            throw new IllegalStateException("참조 대기 상태 아님");
        }

        line.setStatus(ApprLineStatus.REFERRED);
        line.setCommentTxt(comment);
        line.setActedAt(new Date());
        apprLineRepository.save(line);
    }

    // ====================================================================
    // 다음 단계 처리
    // ====================================================================

    @Transactional
    protected void processNextStepIfReady(Long documentId) {

        Integer currentStep =
                apprLineRepository.findCurrentActiveStep(documentId);

        // 더 이상 결재/협조 없음 → 완료
        if (currentStep == null) {
            ApprDocument doc = apprDocumentRepository.findById(documentId)
                    .orElseThrow();
            doc.setStatus(ApprStatus.APPROVED);
            doc.setCompletedAt(new Date());
            apprDocumentRepository.save(doc);
            return;
        }

        List<ApprLine> currentLines =
                apprLineRepository.findByDocumentIdAndStepNo(documentId, currentStep);

        // 반려 존재 시 중단
        boolean rejected = currentLines.stream()
                .anyMatch(l -> l.getStatus() == ApprLineStatus.REJECTED);
        if (rejected) return;

        // 결재/협조만 완료 여부 확인
        boolean allDone = currentLines.stream()
                .filter(l -> !REFERRER.equals(l.getType()))
                .allMatch(l ->
                        l.getStatus() == ApprLineStatus.APPROVED ||
                        l.getStatus() == ApprLineStatus.COLLABORATED
                );

        if (!allDone) return;

        // 다음 step 찾기
        Integer nextStep = currentStep + 1;

        while (true) {

            List<ApprLine> nextLines =
                    apprLineRepository.findByDocumentIdAndStepNo(documentId, nextStep);

            if (nextLines.isEmpty()) {
                ApprDocument doc = apprDocumentRepository.findById(documentId)
                        .orElseThrow();
                doc.setStatus(ApprStatus.APPROVED);
                doc.setCompletedAt(new Date());
                apprDocumentRepository.save(doc);
                return;
            }

            boolean hasFlowActor = nextLines.stream()
                    .anyMatch(l ->
                            APPROVER.equals(l.getType()) ||
                            COLLABORATOR.equals(l.getType())
                    );

            if (!hasFlowActor) {
                nextStep++;
                continue;
            }

            for (ApprLine line : nextLines) {
                if (COLLABORATOR.equals(line.getType())) {
                    line.setStatus(ApprLineStatus.COLLAB_PENDING);
                } else if (APPROVER.equals(line.getType())) {
                    line.setStatus(ApprLineStatus.PENDING);
                } else {
                    line.setStatus(ApprLineStatus.WAITING);
                }
                apprLineRepository.save(line);
            }
            return;
        }
    }

    public List<ApprLine> findPendingTasks(String userId, ApprLineStatus status) {
        return apprLineRepository.findByApproverIdAndStatus(userId, status);
    }

    public List<ApprLine> findReferrerOrCollaboratorTasks(String userId, String lineType) {
        return apprLineRepository.findByApproverIdAndType(userId, lineType);
    }

}
