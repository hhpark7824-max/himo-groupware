package com.elecapp.org.service;

import com.elecapp.org.domain.OrgUnit;
import com.elecapp.org.domain.OrgUser;
import com.elecapp.org.repository.OrgUnitRepository;
import com.elecapp.org.repository.OrgUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrgService {

    private final OrgUnitRepository unitRepo;
    private final OrgUserRepository userRepo;

    public OrgService(
            OrgUnitRepository unitRepo,
            OrgUserRepository userRepo) {
        this.unitRepo = unitRepo;
        this.userRepo = userRepo;
    }

    /** 최상위 조직 */
    public List<OrgUnit> getRootUnits() {
        return unitRepo.findByParentUnitIdIsNullAndUseYnOrderBySortNo("Y");
    }

    /** 하위 조직 */
    public List<OrgUnit> getChildUnits(String parentUnitId) {
        return unitRepo.findByParentUnitIdAndUseYnOrderBySortNo(parentUnitId, "Y");
    }

    /** 조직 소속 사용자 */
    public List<OrgUser> getUsersByUnit(String unitId) {
        return userRepo.findByUnitIdAndUseYn(unitId, "Y");
    }

    public OrgUnit getUnit(String unitId) {
        return unitRepo.findById(unitId)
                .orElseThrow(() -> new IllegalArgumentException("조직 없음"));
    }

}
