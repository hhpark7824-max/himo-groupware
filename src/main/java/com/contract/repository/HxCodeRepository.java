package com.contract.repository;

import com.contract.entity.HxCode;
import com.contract.entity.HxCode.HxCodeId;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface HxCodeRepository extends JpaRepository<HxCode, HxCodeId> {

    @Query(value = """
        SELECT CODE_NAME
          FROM HX_CODE
         WHERE CODE_TYPE = :codeType
           AND CODE_CODE = :codeCode
    """, nativeQuery = true)
    String findNameByTypeAndCode(@Param("codeType") String codeType,
                                 @Param("codeCode") String codeCode);

    @Query(value = """
        SELECT NVL(CODE_CONST, 0)
          FROM HX_CODE
         WHERE CODE_TYPE = :codeType
           AND CODE_CODE = :codeCode
    """, nativeQuery = true)
    BigDecimal findConstByCode(@Param("codeType") String codeType,
                               @Param("codeCode") String codeCode);
}