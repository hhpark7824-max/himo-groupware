package com.elecapp.org.repository;

import com.elecapp.org.domain.OrgUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrgUnitRepository extends JpaRepository<OrgUnit, String> {

    // 최상위 조직
    List<OrgUnit> findByParentUnitIdIsNullAndUseYnOrderBySortNo(String useYn);

    // 하위 조직
    List<OrgUnit> findByParentUnitIdAndUseYnOrderBySortNo(
            String parentUnitId,
            String useYn
    );
}
