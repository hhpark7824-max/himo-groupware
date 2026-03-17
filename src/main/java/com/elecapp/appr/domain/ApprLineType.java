package com.elecapp.appr.domain;

/**
 * 결재선 항목의 유형을 정의하는 Enum 클래스
 */
public enum ApprLineType {
    
    /** 기안자 */
    DRAFTER, 
    
    /** 일반 결재자 (승인/반려 권한) */
    APPROVER, 
    
    /** 참조자 (문서 열람 및 인지 확인) */
    REFERRER, 
    
    /** 협조자 (의견 등록 및 협조 완료 후 다음 단계 진행) */
    COLLABORATOR 
}