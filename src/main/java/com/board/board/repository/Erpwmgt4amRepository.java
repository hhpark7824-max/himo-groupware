package com.board.board.repository;

import com.board.board.entity.ErpWmgt4am;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface Erpwmgt4amRepository extends JpaRepository<ErpWmgt4am, String> {

    @Modifying
    @Query(value = """
        UPDATE ERPWMGT4AM
           SET TAKEOV_DT = :today
         WHERE ODER_NO = :oderNo
        """, nativeQuery = true)
    int updateTakeoverDt(
            @Param("oderNo") String oderNo,
            @Param("today") String today
    );
}
