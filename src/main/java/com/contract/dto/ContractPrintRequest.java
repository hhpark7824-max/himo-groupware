package com.contract.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContractPrintRequest {
    private String poderNo;
    private String signImageBase64;
}
