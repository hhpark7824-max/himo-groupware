package com.contract.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDetailDto {

    private String poderSeq;
    private String pusModel;

    private String sizeCode;
    private String sizeName;

    private String densityCode;
    private String densityName;

    private String lengthCode;
    private String lengthName;

    private String baseDcCode;
    private String baseDcName;

    private String dcGubunCode;
    private String dcGubunName;

    private String dcGubun1Code;
    private String dcGubun1Name;

    private String dcGubun2Code;
    private String dcGubun2Name;

    private String partCode;
    private String partName;

    private String partOptionCode;
    private String partOptionName;

    private String moColorCode;
    private String moColorName;

    private String couponNo;
    private String couponNo2;

    private long baseAmt;
    private long psaleAmt;
    private long sizeAmt;
    private long densityAmt;
    private long lengthAmt;

    private long partAmt;
    private long moColorAmt;
    private long partOptionAmt;
    private long fitAmt;
    private long tcAmt;
    private long hlAmt;
    private long rcmoAmt;
    private long antiAmt;
    private long fedAmt;

    private long baseDcAmt;
    private long dcAmt;
    private long dcAmt1;
    private long addDcAmt;
    private long userDcAmt;
    private long dsDcAmt;
    private long dc10Amt;
    private long couponAmt;
    private long couponAmt2;
    private long promoAmt;

    private String halfVent;
    private String rcmoYn;
    private String bobYn;
    private String fitYn;
    private String tcYn;
    private String hlYn;
    private String fedYn;

    private Double capSize1;
    private Double capSize2;
    private Double circumSize;
}