package com.contract.entity;

import lombok.*;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "HX_CODE")
@IdClass(HxCode.HxCodeId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HxCode {

    @Id
    @Column(name = "CODE_TYPE", length = 4, nullable = false)
    private String codeType;

    @Id
    @Column(name = "CODE_CODE", length = 4, nullable = false)
    private String codeCode;

    @Column(name = "CODE_NAME", length = 100)
    private String codeName;

    @Column(name = "CODE_CONST")
    private BigDecimal codeConst;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class HxCodeId implements Serializable {
        private String codeType;
        private String codeCode;
    }
}