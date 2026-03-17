package com.board.board.repository;

import com.board.board.entity.ErpDummy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ErpCustomerRepository extends JpaRepository<ErpDummy, Long> {

    interface CustomerRow {
        String getSaupjang();
        String getSaupjangName();
        String getMbsNo();
        String getMbsName();
        String getHpNo();
    }

    @Query(value = """
        SELECT
            a.saupjang as saupjang,
            ASPE_SAUPJANG_NAME(a.saupjang) as saupjangName,
            a.MBS_NO   AS mbsNo,
            a.MBS_NAME AS mbsName,
            a.HP_NO    AS hpNo
        FROM ERPWMGT1AC a
        WHERE (
            a.MBS_NAME LIKE '%' || :keyword || '%'
            OR a.MBS_NO LIKE '%' || :keyword || '%'
            OR a.saupjang LIKE '%' || :keyword || '%'
            OR ASPE_SAUPJANG_NAME(a.saupjang) LIKE '%' || :keyword || '%'
        )
        AND ROWNUM <= 50
        ORDER BY a.MBS_NAME
        """, nativeQuery = true)
    List<CustomerRow> searchCustomers(@Param("keyword") String keyword);
}
