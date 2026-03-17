package com.elecapp.org.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Getter
@Setter
@Entity
@Table(name = "ORG_DEPT")
public class OrgDept {

    @Id
    private String deptId;

    private String deptName;

    private String parentDeptId;

    private Integer sortNo;

    private String useYn;
}
