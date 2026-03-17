package com.elecapp.appr.domain;

public enum ApprLineStatus {

    READY,          // [임시 저장] 결재선이 생성되었으나 아직 상신되지 않은 상태

    PENDING,        // [결재 대기] 현재 결재자의 승인/반려 처리를 기다리는 상태

    COLLAB_PENDING, // [협조 대기] 협조자의 의견 입력을 기다리는 상태

    APPROVED,       // [승인 완료] 해당 결재자가 승인 처리를 완료한 상태

    REJECTED,       // [반려] 해당 단계에서 결재가 반려되어 문서 진행이 중단된 상태

    WAITING,        // [순번 대기] 이전 단계 결재/협조가 완료되기를 기다리는 상태

    COLLABORATED,   // [협조 완료] 협조자가 의견 입력을 완료한 상태

    REFERRED        // [참조 완료] 참조자가 문서를 확인(열람)한 상태
}
