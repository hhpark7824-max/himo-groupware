package com.contract.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.contract.entity.Erpwmgt5cm;
import com.contract.entity.Erpwmgt5cmId;

@Repository
public interface Erpwmgt5cmRepository extends JpaRepository<Erpwmgt5cm, Erpwmgt5cmId> {

    List<Erpwmgt5cm> findByPoderNoOrderByPoderSeq(String poderNo);

    @Query(value = "SELECT FN_INS_HAIR_LENGTH(:wanLength, :halfVent, :gubunCode) FROM DUAL", nativeQuery = true)
    Double calcInsHairLength(@Param("wanLength") Double wanLength,
                             @Param("halfVent") String halfVent,
                             @Param("gubunCode") String gubunCode);

    @Query(value = "SELECT ASPE_GET_MODEL_CALC('HAIR_LANGTH', :lengthCode, :bobYn) FROM DUAL", nativeQuery = true)
    Double calcHairLength(@Param("lengthCode") String lengthCode,
                          @Param("bobYn") String bobYn);
}