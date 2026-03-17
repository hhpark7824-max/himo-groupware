package com.contract.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "ERPWMGT8PR")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Erpwmgt8pr {

    @Id
    @Column(name = "PRINT_ID")
    private Long printId;

    @Column(name = "PODER_NO", length = 20, nullable = false)
    private String poderNo;

    @Column(name = "PRINT_DT", length = 14, nullable = false)
    private String printDt;

    @Column(name = "PRINT_USR_ID", length = 20, nullable = false)
    private String printUsrId;

    @Column(name = "PRINT_TYPE", length = 10)
    private String printType;

    @Column(name = "FILE_PATH", length = 300)
    private String filePath;

    @Column(name = "RGST_DT", length = 14)
    private String rgstDt;

    @Column(name = "RGST_USR_ID", length = 20)
    private String rgstUsrId;

    @Column(name = "UPDT_DT", length = 14)
    private String updtDt;

    @Column(name = "UPDT_USR_ID", length = 20)
    private String updtUsrId;
}