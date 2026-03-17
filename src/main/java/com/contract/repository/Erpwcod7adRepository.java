package com.contract.repository;

import com.contract.entity.Erpwcod7ad;
import com.contract.entity.Erpwcod7ad.Erpwcod7adId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface Erpwcod7adRepository extends JpaRepository<Erpwcod7ad, Erpwcod7adId> {

    @Query(value = """
        SELECT NVL(CONST, 0)
        FROM ERPWCOD7AD
        WHERE DC_TYPE  = :type
          AND DC_GUBUN = :gubun
    """, nativeQuery = true)
    Long findConstByGubun(@Param("type") String type,
                          @Param("gubun") String gubun);

    @Query(value = """
        SELECT RMK
        FROM ERPWCOD7AD
        WHERE DC_TYPE  = :dcType
          AND DC_GUBUN = :dcGubun
    """, nativeQuery = true)
    String findRmkByGubun(@Param("dcType") String dcType,
                          @Param("dcGubun") String dcGubun);
}