// com.elecapp.appr.repository.ApprLineRepository.java

package com.elecapp.appr.repository;

import com.elecapp.appr.domain.ApprLine;
import com.elecapp.appr.domain.ApprLineStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ApprLineRepository extends JpaRepository<ApprLine, Long> {

    void deleteByDocumentId(Long documentId);
    
    List<ApprLine> findByDocumentIdOrderByStepNoAsc(Long documentId); 

    // 1. 내가 결재할 문서 조회 (APPROVER + PENDING)
    List<ApprLine> findByApproverIdAndStatus(String userId, ApprLineStatus status); 

    // 2. 내가 참조/협조할 문서 조회 (Type으로만 필터링)
    List<ApprLine> findByApproverIdAndType(String userId, String type);
    
    /**
     * 문서 상세 페이지에서 현재 로그인 사용자의 PENDING 또는 PENDING_COLLABORATION 항목을 찾기 위해 사용.
     * @param documentId 문서 ID
     * @param approverId 사용자 ID
     * @param statuses PENDING, PENDING_COLLABORATION
     * @return 해당 항목 (Optional)
     */
    Optional<ApprLine> findByDocumentIdAndApproverIdAndStatusIn(Long documentId, String approverId, Set<ApprLineStatus> statuses);

    
    // =================================================================================
    // Next Step Logic을 위한 쿼리 메서드
    // =================================================================================

    /**
     * 특정 문서에 대해 PENDING 또는 PENDING_COLLABORATION 상태인 결재선 항목들 중 
     * 가장 낮은 StepNo(순번)를 찾습니다.
     */
    @Query("SELECT MIN(l.stepNo) FROM ApprLine l WHERE l.documentId = :documentId AND l.status IN :statuses")
    Integer findMinStepNoByDocumentIdAndStatusIn(@Param("documentId") Long documentId, @Param("statuses") Set<ApprLineStatus> statuses);

    /**
     * 특정 문서 ID와 StepNo에 해당하는 모든 결재선 항목을 조회합니다.
     */
    List<ApprLine> findByDocumentIdAndStepNo(Long documentId, Integer stepNo);

    @Query("""
        select min(l.stepNo)
        from ApprLine l
        where l.documentId = :documentId
        and l.type in ('APPROVER', 'COLLABORATOR')
        and l.status in ('PENDING', 'PENDING_COLLABORATION')
    """)
    Integer findCurrentActiveStep(Long documentId);




}