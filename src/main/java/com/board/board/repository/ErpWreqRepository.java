package com.board.board.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ErpWreqRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 싸인 완료 처리
     */
    public int updateSignComplete(String oderNo, String signUser) {

        String sql = """
            UPDATE ERPWREQ1AM
               SET SIGN_YN    = 'Y',
                   CNFM_YN    = 'Y',
                   CNFM_DT    = TO_CHAR(SYSDATE, 'YYYYMMDD'),
                   CNFM_CNDTN = ?,
                   REV_DT     = TO_CHAR(SYSDATE, 'YYYY.MM.DD HH24:MI:SS'),
                   REV_USR_ID = ?,
                   SIGN_GRP   = ?
             WHERE ODER_NO = ?
        """;

        return jdbcTemplate.update(
                sql,
                signUser,
                signUser,
                oderNo,
                oderNo
        );
    }
}
