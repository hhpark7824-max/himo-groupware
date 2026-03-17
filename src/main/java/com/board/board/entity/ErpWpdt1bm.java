package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "ERPWPDT1BM")
public class ErpWpdt1bm {

    @EmbeddedId
    private ErpWpdt1bmId id;

    @Column(name = "MBS_NO", length = 11)
    private String mbsNo;

    @Column(name = "RSN_DESC", length = 4000)
    private String rsnDesc;

    @Column(name = "RGST_DT", length = 20)
    private String rgstDt;

    @Column(name = "RGST_USR_ID", length = 20)
    private String rgstUsrId;

    @Column(name = "SIGN_GRP", length = 12)
    private String signGrp;

    @Column(name = "CNFM_USR_ID", length = 20)
    private String cnfmUsrId;
}
