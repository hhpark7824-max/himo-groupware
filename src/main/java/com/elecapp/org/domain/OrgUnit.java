package com.elecapp.org.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "ORG_UNIT")
public class OrgUnit {

    @Id
    @Column(name = "UNIT_ID", length = 20)
    private String unitId;

    @Column(name = "UNIT_NAME", nullable = false, length = 100)
    private String unitName;

    @Column(name = "PARENT_UNIT_ID", length = 20)
    private String parentUnitId;

    @Column(name = "UNIT_LEVEL", nullable = false)
    private Integer unitLevel;

    @Column(name = "SORT_NO")
    private Integer sortNo;

    @Column(name = "USE_YN", length = 1)
    private String useYn = "Y";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.useYn == null) {
            this.useYn = "Y";
        }
        if (this.createdAt == null) {
            this.createdAt = new Date();
        }
    }
}
