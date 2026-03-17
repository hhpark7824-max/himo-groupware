package com.contract.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

/**
 * HX_CODE 복합키 식별 클래스
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HxCodeId implements Serializable {

    private String codeType;
    private String codeCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HxCodeId)) return false;
        HxCodeId that = (HxCodeId) o;
        return Objects.equals(codeType, that.codeType)
            && Objects.equals(codeCode, that.codeCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codeType, codeCode);
    }
}
