// ============================================================================
// 1) ErpWpdt1amRepository.java   (ERPWPDT1AM 업데이트)
//    - PB 로직: OD_CLSS='2'로 만들고(지점보관/인수), IN_DT/IN_SAUPJANG 반영
// ============================================================================
package com.board.board.repository;

import com.board.board.entity.ErpDummy;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ErpWpdt1amRepository extends JpaRepository<ErpDummy, Long> {

    @Modifying
    @Query(value = """
        UPDATE ERPWPDT1AM
           SET IN_DT       = :today,
               IN_SAUPJANG = :saupjang,
               EX_SAUPJANG = NULL,
               OD_CLSS     = '2',
               REV_DT      = TO_CHAR(SYSDATE, 'YYYY.MM.DD HH24:MI:SS'),
               REV_USR_ID  = :userId
         WHERE ODER_NO = :oderNo
        """, nativeQuery = true)
    int updateReceive(
            @Param("oderNo") String oderNo,
            @Param("today") String today,        // yyyyMMdd
            @Param("saupjang") String saupjang,
            @Param("userId") String userId
    );
}
