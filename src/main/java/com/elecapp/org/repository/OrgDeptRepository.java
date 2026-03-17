package com.elecapp.org.repository;

import com.elecapp.org.domain.OrgDept;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrgDeptRepository extends JpaRepository<OrgDept, String> {

    List<OrgDept> findByUseYnOrderBySortNo(String useYn);
}
