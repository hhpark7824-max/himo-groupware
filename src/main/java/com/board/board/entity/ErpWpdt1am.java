package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "ERPWPDT1AM")
public class ErpWpdt1am {

    @Id
    @Column(name = "ODER_NO", length = 13)
    private String oderNo;

    @Column(name = "IN_DT", length = 8)
    private String inDt;

    @Column(name = "IN_SAUPJANG", length = 4)
    private String inSaupjang;

    @Column(name = "EX_SAUPJANG", length = 4)
    private String exSaupjang;

    @Column(name = "OD_CLSS", length = 1)
    private String odClss;

    @Column(name = "REV_DT", length = 20)
    private String revDt;

    @Column(name = "REV_USR_ID", length = 20)
    private String revUsrId;
}
