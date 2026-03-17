package com.elecapp.appr.domain;

public enum ApprStatus {
    /** 임시 저장 */
    DRAFT,
    
    /** 결재 진행 중 */
    IN_PROGRESS,
    
    /** 최종 승인 완료 */
    APPROVED,
    
    /** 반려됨 */
    REJECTED
}