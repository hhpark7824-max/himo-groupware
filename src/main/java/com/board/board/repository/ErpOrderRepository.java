package com.board.board.repository;

import com.board.board.entity.ErpDummy;
import com.board.board.dto.OrderDetailDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ErpOrderRepository extends JpaRepository<ErpDummy, Long> {

    /* =========================
       오더 목록
     ========================= */
    interface OrderRow {
        String getOderNo();
        String getModel();
        String getOderDt();
        String getOderStatus();
    }

    @Query(value = """
        SELECT
            a.ODER_NO     AS oderNo,
            a.MODEL       AS model,
            a.ODER_DT     AS oderDt,
            a.ODER_STATUS AS oderStatus
        FROM ERPWMGT4AM a
        WHERE a.MBS_NO = :mbsNo
        ORDER BY a.ODER_DT DESC
        """, nativeQuery = true)
    List<OrderRow> findOrdersByCustomer(@Param("mbsNo") String mbsNo);

    /* =========================
       서명 여부 포함 오더
     ========================= */
    interface OrderRowWithSign {
        String getOderNo();
        String getModel();
        String getOderDt();
        String getOderStatus();
        String getSignedYn();
        Long getSaleAmount(); // (이미 select에 있으니 인터페이스에도 있으면 편함)
    }

    @Query(value = """
        SELECT
            a.ODER_NO     AS oderNo,
            a.MODEL       AS model,
            a.ODER_DT     AS oderDt,
            a.ODER_STATUS AS oderStatus,
            a.SALE_AMOUNT AS saleAmount,
            CASE
                WHEN s.ODER_NO IS NULL THEN 'N'
                ELSE 'Y'
            END AS signedYn
        FROM ERPWMGT4AM a
        LEFT JOIN ORDER_SIGN s
               ON s.ODER_NO = a.ODER_NO
              AND s.SIGN_TYPE = :signType
        WHERE a.MBS_NO = :mbsNo
        ORDER BY a.ODER_DT DESC
        """, nativeQuery = true)
    List<OrderRowWithSign> findOrdersByCustomerWithSign(
            @Param("mbsNo") String mbsNo,
            @Param("signType") String signType
    );

    /* =========================
       SAUPJANG 조회
     ========================= */
    @Query(value = """
        SELECT a.SAUPJANG
          FROM ERPWMGT4AM a
         WHERE a.ODER_NO = :oderNo
        """, nativeQuery = true)
    String findSaupjangByOderNo(@Param("oderNo") String oderNo);

    /* =========================
        확인자 조회 (ERPIHRM2AM)
     ========================= */
    interface ConfirmUserRow {
        String getUserId();
        String getUserName();
    }

    @Query(value = """
        SELECT
            s.EMP_NO  AS userId,
            s.KNAME   AS userName
        FROM HIMO.ERPIHRM2AM s
        WHERE s.SAUPJANG = :saupjang
          AND (s.RSGN_DT IS NULL OR TRIM(s.RSGN_DT) = '')
        ORDER BY s.KNAME
    """, nativeQuery = true)
    List<ConfirmUserRow> findConfirmUsersBySaupjang(
            @Param("saupjang") String saupjang
    );

    /* =========================
       오더 상세  (여기만 변경)
       - origin_oder_no의 sale_amount 우선, 없으면 현재 sale_amount
     ========================= */
    @Query(value = """
        SELECT
            a.ODER_NO   AS oderNo,
            a.MODEL     AS model,
            a.ODER_DT   AS oderDt,
            b.MBS_NO    AS mbsNo,
            b.MBS_NAME  AS mbsName,
            b.HP_NO     AS hpNo,
            NVL(o.SALE_AMOUNT, a.SALE_AMOUNT) AS saleAmount
        FROM ERPWMGT4AM a
        LEFT JOIN ERPWMGT4AM o
               ON o.ODER_NO = a.ORIGIN_ODER_NO
        JOIN ERPWMGT1AC b
          ON a.MBS_NO = b.MBS_NO
        WHERE a.ODER_NO = :oderNo
    """, nativeQuery = true)
    Optional<OrderDetailDto> findOrderDetailForSign(@Param("oderNo") String oderNo);
}