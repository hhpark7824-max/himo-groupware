package com.elecapp.org.repository;

import com.elecapp.org.domain.OrgUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrgUserRepository extends JpaRepository<OrgUser, String> {

    List<OrgUser> findByUnitIdAndUseYn(String unitId, String useYn);

    List<OrgUser> findByManagerIdAndUseYn(String managerId, String useYn);
}
