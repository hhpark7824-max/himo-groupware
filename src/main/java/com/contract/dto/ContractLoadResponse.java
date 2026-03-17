package com.contract.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractLoadResponse {
    private ContractHeaderDto head;
    private List<ContractDetailDto> details;
}