package com.contract.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ERPWMGT5CM")
@IdClass(Erpwmgt5cmId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Erpwmgt5cm {

    @Id @Column(name = "PODER_NO", length = 13, nullable = false)
    private String poderNo;

    @Id @Column(name = "PODER_SEQ", length = 3, nullable = false)
    private String poderSeq;

    @Column(name = "PUS_MODEL", length = 20, nullable = false)
    private String pusModel;

    @Column(name = "MBS_NO", length = 11)
    private String mbsNo;

    @Column(name = "EMP_NO", length = 8)
    private String empNo;

    @Column(name = "SIZE_CODE", length = 4, nullable = false)
    private String sizeCode;

    @Column(name = "CAP_SIZE1")
    private BigDecimal capSize1;

    @Column(name = "CAP_SIZE2")
    private BigDecimal capSize2;

    @Column(name = "DENSITY_CODE", length = 4, nullable = false)
    private String densityCode;

    @Column(name = "LENGTH_CODE", length = 4, nullable = false)
    private String lengthCode;

    @Column(name = "PART_CODE", length = 4)
    private String partCode;

    @Column(name = "ANTI_YN", length = 1)
    private String antiYn;

    @Column(name = "ANTI_AMT")
    private BigDecimal antiAmt;

    @Column(name = "DC_GUBUN", length = 4)
    private String dcGubun;

    @Column(name = "DC_GUBUN1", length = 4)
    private String dcGubun1;

    @Column(name = "DC_RATE")
    private BigDecimal dcRate;

    @Column(name = "DC_RATE1")
    private BigDecimal dcRate1;

    @Column(name = "USER_DC")
    private BigDecimal userDc;

    @Column(name = "BASE_AMT")
    private BigDecimal baseAmt;

    @Column(name = "PSALE_AMT")
    private BigDecimal psaleAmt;

    @Column(name = "C_ODER_NO", length = 12)
    private String cOderNo;

    @Column(name = "C_ODER_DT", length = 8)
    private String cOderDt;

    @Column(name = "C_ODER_YN", length = 1)
    private String cOderYn;

    @Column(name = "RGST_DT", length = 20)
    private String rgstDt;

    @Column(name = "REV_DT", length = 20)
    private String revDt;

    @Column(name = "RGST_USR_ID", length = 20)
    private String rgstUsrId;

    @Column(name = "REV_USR_ID", length = 20)
    private String revUsrId;

    @Column(name = "DS_ODER_NO", length = 12)
    private String dsOderNo;

    @Column(name = "DS_DC_AMT")
    private BigDecimal dsDcAmt;

    @Column(name = "RCMO_YN", length = 1)
    private String rcmoYn;

    @Column(name = "RCMO_AMT")
    private BigDecimal rcmoAmt;

    @Column(name = "ADD_DC_RATE")
    private BigDecimal addDcRate;

    @Column(name = "DC_GUBUN2", length = 4)
    private String dcGubun2;

    @Column(name = "DC_RATE2")
    private BigDecimal dcRate2;

    @Column(name = "BASE_DC_AMT")
    private BigDecimal baseDcAmt;

    @Column(name = "BASE_DC_CD", length = 4)
    private String baseDcCode;

    @Column(name = "PROMO_NO", length = 20)
    private String promoNo;

    @Column(name = "RE_3D_YN", length = 1)
    private String re3dYn;

    @Column(name = "HALF_VENT", length = 2)
    private String halfVent;

    @Column(name = "DC_10_AMT")
    private BigDecimal dc10Amt;

    @Column(name = "ODER_DIV", length = 1)
    private String oderDiv;

    @Column(name = "FIT_YN", length = 1)
    private String fitYn;

    @Column(name = "FIT_AMT")
    private BigDecimal fitAmt;

    @Column(name = "PART_AMT")
    private BigDecimal partAmt;

    @Column(name = "CIRCUM_SIZE")
    private BigDecimal circumSize;

    @Column(name = "TC_YN", length = 1)
    private String tcYn;

    @Column(name = "TC_AMT")
    private BigDecimal tcAmt;

    @Column(name = "HL_YN", length = 1)
    private String hlYn;

    @Column(name = "HL_AMT")
    private BigDecimal hlAmt;

    @Column(name = "PROMO_AMT")
    private BigDecimal promoAmt;

    @Column(name = "FED_YN", length = 1)
    private String fedYn;

    @Column(name = "COUPON_NO", length = 20)
    private String couponNo;

    @Column(name = "COUPON_AMT")
    private BigDecimal couponAmt;

    @Column(name = "COUPON_NO2", length = 20)
    private String couponNo2;

    @Column(name = "COUPON_AMT2")
    private BigDecimal couponAmt2;

    @Column(name = "MO_COLOR", length = 4)
    private String moColor;

    @Column(name = "MO_COLOR_AMT")
    private BigDecimal moColorAmt;

    @Column(name = "PART_OPTION", length = 4)
    private String partOption;

    @Column(name = "PART_OPTION_AMT")
    private BigDecimal partOptionAmt;

    @Column(name = "BOB_YN", length = 1)
    private String bobYn;

    @Column(name = "ADD_DC_AMT")
    private BigDecimal addDcAmt;

    @Column(name = "DC_AMT")
    private BigDecimal dcAmt;

    @Column(name = "DC_AMT1")
    private BigDecimal dcAmt1;

    @Column(name = "FED_AMT")
    private BigDecimal fedAmt;
}