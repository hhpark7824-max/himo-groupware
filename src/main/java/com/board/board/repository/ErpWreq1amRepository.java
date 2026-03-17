package com.board.board.repository;

import com.board.board.entity.ErpWreq1am;
import com.board.board.entity.ErpWreq1amId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ErpWreq1amRepository
        extends JpaRepository<ErpWreq1am, ErpWreq1amId> {

    /* =========================================================
       PHP:
       SELECT TO_CHAR(NVL(TO_NUMBER(MAX(SER_NO)),0) + 1, 'FM000')
         FROM ERPWREQ1AM
        WHERE SAUPJANG = ?
          AND REQ_DT   = ?
       ========================================================= */
    @Query(
        value = """
                SELECT LPAD(NVL(TO_NUMBER(MAX(SER_NO)), 0) + 1, 3, '0')
                  FROM ERPWREQ1AM
                 WHERE SAUPJANG = :saupjang
                   AND REQ_DT   = :reqDt
                """,
        nativeQuery = true
    )
    String findNextSerNo(
        @Param("saupjang") String saupjang,
        @Param("reqDt") String reqDt
    );


    /* =========================================================
       PHP:
       DELETE ERPWREQ1AM WHERE ODER_NO = ?
       (서명 재등록 대비, 기존 데이터 제거)
       ========================================================= */
    @Modifying
    @Transactional
    @Query(
        value = """
                DELETE FROM ERPWREQ1AM
                 WHERE ODER_NO = :oderNo
                """,
        nativeQuery = true
    )
    void deleteByOderNo(@Param("oderNo") String oderNo);


    /* =========================================================
       PHP:
       SELECT TO_CHAR(
              NVL(TO_NUMBER(MAX(SUBSTR(SIGN_GRP,9,4))),0) + 1,
              'FM0000')
         FROM ERPWREQ1AM
        WHERE SAUPJANG = ?
          AND REQ_DT LIKE SUBSTR(?,1,6)||'%'
       
       → SIGN_GRP 생성용 시퀀스
       ========================================================= */
    @Query(
        value = """
                SELECT LPAD(
                           NVL(TO_NUMBER(MAX(SUBSTR(SIGN_GRP, 9, 4))), 0) + 1,
                           4,
                           '0'
                       )
                  FROM ERPWREQ1AM
                 WHERE SAUPJANG = :saupjang
                   AND REQ_DT LIKE :yyyymm || '%'
                """,
        nativeQuery = true
    )
    String findNextSignGrpSeq(
        @Param("saupjang") String saupjang,
        @Param("yyyymm") String yyyymm
    );

}
