package com.elecapp.appr.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;
@Entity
@Table(
    name = "APPR_LINE",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"DOCUMENT_ID", "APPROVER_ID"})
    }
)
@SequenceGenerator(
    name = "SEQ_APPR_LINE_GEN",
    sequenceName = "SEQ_APPR_LINE",
    allocationSize = 1
)
@Getter
@Setter
public class ApprLine {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_APPR_LINE_GEN")
    private Long id;

    @Column(name = "DOCUMENT_ID", nullable = false)
    private Long documentId;

    @Column(name = "STEP_NO", nullable = false)
    private Integer stepNo; //  모든 결재선의 순번 (1부터)

    @Column(name = "APPROVER_ID", nullable = false, length = 50)
    private String approverId;

    @Column(name = "TYPE", nullable = false, length = 20)
    private String type; // APPROVER, COLLABORATOR, REFER

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private ApprLineStatus status;

    @Column(name = "COMMENT_TXT", length = 500)
    private String commentTxt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ACTED_AT")
    private Date actedAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt;

    @Transient
    private ApprDocument document;

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
        if (this.status == null) {
            this.status = ApprLineStatus.READY;
        }
    }
}
