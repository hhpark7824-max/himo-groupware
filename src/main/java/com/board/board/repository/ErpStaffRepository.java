package com.board.board.repository;

import com.board.board.dto.ConfirmUserDto;
import com.board.board.entity.ErpStaffDummy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ErpStaffRepository
        extends JpaRepository<ErpStaffDummy, String> {

    @Query(value = """
        SELECT
            s.EMP_NO AS userId,
            s.KNAME  AS userName
        FROM HIMO.ERPIHRM2AM s
        WHERE s.SAUPJANG = :saupjang
          AND (s.RSGN_DT IS NULL OR TRIM(s.RSGN_DT) = '')
        ORDER BY s.KNAME
        """, nativeQuery = true)
    List<ConfirmUserDto> findActiveStaffBySaupjang(
            @Param("saupjang") String saupjang
    );
}
