package com.contract.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ERPWMGT5CA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Erpwmgt5ca {

    @Id
    @Column(name = "PODER_NO", length = 13)
    private String poderNo;

    @Column(name = "PODER_GUBUN", length = 1)
    private String poderGubun;

    @Column(name = "PODER_DT", length = 8)
    private String poderDt;

    @Column(name = "SAUPJANG", length = 4)
    private String saupjang;

    @Column(name = "PHONE_NO", length = 30)
    private String phoneNo;

    @Column(name = "GENDER", length = 1)
    private String gender;

    @Column(name = "MBS_NO", length = 11)
    private String mbsNo;

    @Column(name = "MBS_NAME", length = 30)
    private String mbsName;

    @Column(name = "SMS_YN", length = 1)
    private String smsYn;

    @Column(name = "PODER_PCS")
    private BigDecimal poderPcs;

    @Column(name = "AS_ADD_CNT")
    private BigDecimal asAddCnt;

    @Column(name = "PSALE_AMT")
    private BigDecimal psaleAmt;

    @Column(name = "CONFIRM_YN", length = 1)
    private String confirmYn;

    @Column(name = "CONFIRM_DT", length = 8)
    private String confirmDt;

    @Column(name = "EXP_GVN_DT", length = 8)
    private String expGvnDt;

    @Column(name = "BRTH_DT", length = 8)
    private String brthDt;

    @Column(name = "U_EMPNO", length = 8)
    private String uEmpno; // 확인자(상담자)
}