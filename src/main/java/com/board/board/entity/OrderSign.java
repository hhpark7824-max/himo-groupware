package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "ORDER_SIGN",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_ORDER_SIGN",
                columnNames = {"SIGN_TYPE", "ODER_NO", "RECEIPT_TYPE"}
        )
)
public class OrderSign {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ORDER_SIGN_GEN")
    @SequenceGenerator(
            name = "SEQ_ORDER_SIGN_GEN",
            sequenceName = "SEQ_ORDER_SIGN",
            allocationSize = 1
    )
    @Column(name = "SIGN_ID")
    private Long signId;

    @Column(name = "SIGN_TYPE", length = 10, nullable = false)
    private String signType;

    // 인수증 종류: BEFORE_FITTING / NO_FITTING / STORAGE / FITTING
    @Column(name = "RECEIPT_TYPE", nullable = true, length = 20)
    private String receiptType;

    @Column(name = "MBS_NO", length = 20, nullable = false)
    private String mbsNo;

    @Column(name = "ODER_NO", length = 30, nullable = false)
    private String oderNo;

    @Column(name = "SIGN_TEXT", length = 1000, nullable = false)
    private String signText;

    @Column(name = "SIGN_FILE_PATH", length = 500, nullable = false)
    private String signFilePath;

    @Column(name = "SIGN_DT", nullable = false)
    private LocalDateTime signDt;

    @Column(name = "SIGN_USER", length = 50)
    private String signUser;

    @Column(name = "SIGN_IP", length = 50)
    private String signIp;

    @Column(name = "FILE_PATH", length = 255)
    private String filePath;

    /** 확인자 */
    @Column(name = "CONFIRM_USER", length = 50)
    private String confirmUser;

    @PrePersist
    public void prePersist() {
        if (this.signDt == null) {
            this.signDt = LocalDateTime.now();
        }
    }
}