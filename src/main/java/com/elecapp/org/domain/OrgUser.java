package com.elecapp.org.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "ORG_USER")
public class OrgUser {

    @Id
    @Column(name = "USER_ID", length = 50)
    private String userId;

    @Column(name = "USER_NAME", nullable = false, length = 100)
    private String userName;

    @Column(name = "UNIT_ID", nullable = false, length = 20)
    private String unitId;

    @Column(name = "JOB_TITLE", length = 50)
    private String jobTitle;

    @Column(name = "MANAGER_ID", length = 50)
    private String managerId;

    @Column(name = "USE_YN", length = 1)
    private String useYn = "Y";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.useYn == null) this.useYn = "Y";
        if (this.createdAt == null) this.createdAt = new Date();
    }
}
