// ============================================================================
// 2) ErpWpdt1bmRepository.java   (ERPWPDT1BM 인수 이력 INSERT)
//    - PB 탭2 조회 핵심: SIGN_GRP IS NOT NULL + CNFM_USR_ID(확인자)
// ============================================================================
package com.board.board.repository;

import com.board.board.entity.ErpDummy;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ErpWpdt1bmRepository extends JpaRepository<ErpDummy, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO ERPWPDT1BM (
            ODER_NO,
            IO_DT,
            SAUPJANG,
            IO_GUBN,
            MBS_NO,
            RSN_DESC,
            RGST_DT,
            RGST_USR_ID,
            SIGN_GRP,
            CNFM_USR_ID
        ) VALUES (
            :oderNo,
            :today,
            :saupjang,
            'I',
            :mbsNo,
            :rsnDesc,
            TO_CHAR(SYSDATE, 'YYYY.MM.DD HH24:MI:SS'),
            :userId,
            :signGrp,
            :confirmUser
        )
        """, nativeQuery = true)
    int insertReceiveHistory(
            @Param("oderNo") String oderNo,
            @Param("today") String today,           // yyyyMMdd
            @Param("saupjang") String saupjang,
            @Param("mbsNo") String mbsNo,
            @Param("rsnDesc") String rsnDesc,
            @Param("userId") String userId,
            @Param("signGrp") String signGrp,       // 12자리(예: saupjang + YYMM + seq)
            @Param("confirmUser") String confirmUser
    );
}
