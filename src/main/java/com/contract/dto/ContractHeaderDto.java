package com.contract.dto;

import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContractHeaderDto {

    private String poderNo;
    private String poderDt;       // 견적일자
    private String confirmYn;     // 계약 Y/N
    private String confirmDt;     // 계약일자

    private String saupjang;
    private String phoneNo;
    private String mbsNo;
    private String mbsName;

    private String gender;
    private String birthDt;
    private String smsYn;         // INFO_SMS 우선 / fallback SMS_YN

    private BigDecimal psaleAmt;

    // 양식용 추가
    private String customerAddr;   // ERPWMGT1AC.H_ADDR
    private String deliveryDueDt;  // ERPWMGT5CA.EXP_GVN_DT
    private String freeAsCnt;      // ERPWMGT5CA.AS_ADD_CNT
    private String poderPcs;       // ERPWMGT5CA.PODER_PCS
    private String confirmUserId;  // ERPWMGT5CA.U_EMPNO
    private String remark;         // 현재 없으면 빈값
}