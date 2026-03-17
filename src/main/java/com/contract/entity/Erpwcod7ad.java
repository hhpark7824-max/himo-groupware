package com.contract.entity;

import lombok.*;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "ERPWCOD7AD")
@IdClass(Erpwcod7ad.Erpwcod7adId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Erpwcod7ad {

    @Id @Column(name = "DC_TYPE", length = 15, nullable = false)
    private String dcType;

    @Id @Column(name = "DC_GUBUN", length = 15, nullable = false)
    private String dcGubun;

    @Id @Column(name = "TARGET_TYPE", length = 3, nullable = false)
    private String targetType;

    @Id @Column(name = "SEQ", length = 3, nullable = false)
    private String seq;

    @Column(name = "TARGET_CD", length = 15)
    private String targetCd;

    @Column(name = "TARGET_DATA", length = 15)
    private String targetData;

    @Column(name = "CONST")
    private BigDecimal constValue;

    @Column(name = "GROUP_DIV", length = 6)
    private String groupDiv;

    @Column(name = "RMK", length = 200)
    private String rmk;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Erpwcod7adId implements Serializable {
        private String dcType;
        private String dcGubun;
        private String targetType;
        private String seq;
    }
}