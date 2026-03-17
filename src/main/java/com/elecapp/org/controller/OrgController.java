package com.elecapp.org.controller;

import com.elecapp.org.domain.OrgUnit;
import com.elecapp.org.domain.OrgUser;
import com.elecapp.org.service.OrgService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/org")
public class OrgController {

    private final OrgService orgService;

    public OrgController(OrgService orgService) {
        this.orgService = orgService;
    }

    /**
     * 최상위 조직 목록 조회 (트리 초기 로딩용)
     * GET /org/units/root
     */
    @GetMapping("/units/root")
    public List<OrgUnit> rootUnits() {
        return orgService.getRootUnits();
    }

    /**
     * 특정 조직의 단일 정보 조회
     * GET /org/units/{unitId}
     */
    @GetMapping("/units/{unitId}")
    public OrgUnit unit(@PathVariable String unitId) {
        // 이 API는 주로 조직 상세 정보를 가져올 때 사용됩니다.
        return orgService.getUnit(unitId); 
    }

    /**
     * 특정 조직의 바로 아래 하위 조직 목록 조회 (트리 확장 시 사용)
     * GET /org/units/{parentUnitId}/children
     */
    @GetMapping("/units/{parentUnitId}/children")
    public List<OrgUnit> childUnits(@PathVariable String parentUnitId) {
        // 이 메서드가 JavaScript의 fetch(`/org/units/${unitId}/children`)와 매핑됩니다.
        // orgService.getChildUnits()는 'parentUnitId'를 부모 ID로 갖는 조직 목록을 반환해야 합니다.
        return orgService.getChildUnits(parentUnitId);
    }

    /**
     * 특정 조직에 속한 사용자 목록 조회
     * GET /org/units/{unitId}/users
     */
    @GetMapping("/units/{unitId}/users")
    public List<OrgUser> usersByUnit(@PathVariable String unitId) {
        return orgService.getUsersByUnit(unitId);
    }
}