// ============================================================================
// 3) ErpWmgt4amUpdateRepository.java  (ERPWMGT4AM TAKEOV_DT 업데이트)
//    - PB 조건에서 TAKEOV_DT로 상태 판단하는 케이스가 있어서 같이 반영
// ============================================================================
package com.board.board.repository;

import com.board.board.entity.ErpDummy;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ErpWmgt4amUpdateRepository extends JpaRepository<ErpDummy, Long> {

    @Modifying
    @Query(value = """
        UPDATE ERPWMGT4AM
           SET TAKEOV_DT = :today
         WHERE ODER_NO = :oderNo
        """, nativeQuery = true)
    int updateTakeoverDt(
            @Param("oderNo") String oderNo,
            @Param("today") String today            // yyyyMMdd
    );
}
