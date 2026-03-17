package com.elecapp.appr.domain;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "APPR_ACTION")
@SequenceGenerator(
    name = "SEQ_APPR_ACTION_GEN",
    sequenceName = "SEQ_APPR_ACTION",
    allocationSize = 1
)
public class ApprAction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_APPR_ACTION_GEN")
    @Column(name = "ID")
    private Long id;

    @Column(name = "DOCUMENT_ID", nullable = false)
    private Long documentId;

    @Column(name = "ACTION_TYPE", length = 20, nullable = false)
    private String actionType;

    @Column(name = "ACTOR_ID", length = 50, nullable = false)
    private String actorId;

    @Column(name = "STEP_NO")
    private Integer stepNo;

    @Column(name = "MESSAGE", length = 1000)
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT", nullable = false)
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
    }

    // getter / setter
}
