package com.contract.repository;

import com.contract.entity.Erpwmgt8pr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface Erpwmgt8prRepository extends JpaRepository<Erpwmgt8pr, Long> {

    @Query(value = "SELECT NVL(MAX(PRINT_ID), 0) + 1 FROM ERPWMGT8PR", nativeQuery = true)
    Long nextPrintIdByMax();
}