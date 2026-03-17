// com.elecapp.appr.domain.ApprDocument.java (수정된 전체 코드)

package com.elecapp.appr.domain;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Getter
@Setter
@Entity
@Table(name = "APPR_DOCUMENT")
public class ApprDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_APPR_DOC_GEN")
    private Long id;

    @Column(name = "DOC_NO", length = 30)
    private String docNo;

    @Column(nullable = false, length = 200)
    private String title = "제목 없음";

    @Lob
    @Column(nullable = false)
    private String content = "";

    @Column(nullable = false, length = 50)
    private String writerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprStatus status;

    // 필수
    @Column(name = "CURRENT_STEP", nullable = false)
    private Integer currentStep;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT", nullable = false)
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATED_AT", nullable = false)
    private Date updatedAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SUBMITTED_AT")
    private Date submittedAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "COMPLETED_AT")
    private Date completedAt;

    // 🔥 필수 (낙관적 락)
    @Version
    @Column(nullable = false)
    private Long version;

    @PrePersist
    protected void onCreate() {
        Date now = new Date();
        this.createdAt = now;
        this.updatedAt = now;

        if (this.status == null) {
            this.status = ApprStatus.DRAFT;
        }

        if (this.currentStep == null) {
            this.currentStep = 1;
        }

        // 이게 빠져 있어서 터진 것
        if (this.content == null) {
            this.content = "";
        }

        if (this.title == null) {
            this.title = "제목 없음";
        }
    }


    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }
}
