package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;


@Entity
@Table(name = "ERPWREQ1AM")
@Getter
@Setter
public class ErpWreq1am {

    /** 복합 PK */
    @EmbeddedId
    private ErpWreq1amId id;

    /** 요청자사번 */
    @Column(name = "REQ_CNDTN", length = 7, nullable = false)
    private String reqCndtn;

    /** 오더번호 */
    @Column(name = "ODER_NO", length = 12, nullable = false)
    private String oderNo;

    /** 확인일자 (수정일) */
    @Column(name = "CNFM_DT", length = 8)
    private String cnfmDt;

    /** 확인자 (수정자) */
    @Column(name = "CNFM_CNDTN", length = 7)
    private String cnfmCndtn;

    /** 처리 Y/N */
    @Column(name = "CNFM_YN", length = 1)
    private String cnfmYn;

    /** 사유 */
    @Column(name = "RMK", length = 100)
    private String rmk;


    
    /** 등록일자 */
    @Column(name = "RGST_DT", length = 20, nullable = false)
    private String rgstDt;
    /** 수정일자 */
    @Column(name = "REV_DT", length = 20)
    private String revDt;


    /** 등록자 */
    @Column(name = "RGST_USR_ID", length = 20, nullable = false)
    private String rgstUsrId;

    /** 수정자 */
    @Column(name = "REV_USR_ID", length = 20)
    private String revUsrId;

    /** 결재서번호 */
    @Column(name = "PODER_NO", length = 13)
    private String poderNo;

    /** 요청구분 (1:폐기요청, 2:보상판매) */
    @Column(name = "REQ_DIV", length = 1)
    private String reqDiv;

    /** 서명 Y/N */
    @Column(name = "SIGN_YN", length = 1)
    private String signYn;

    /** 서명 그룹 */
    @Column(name = "SIGN_GRP", length = 12)
    private String signGrp;
}
