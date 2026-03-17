package com.contract.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "ERPWMGT1AC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Erpwmgt1ac {

    @Id
    @Column(name = "MBS_NO", length = 11)
    private String mbsNo;

    @Column(name = "SAUPJANG", length = 4)
    private String saupjang;

    @Column(name = "MBS_NAME", length = 30)
    private String mbsName;

    @Column(name = "GENDER", length = 1)
    private String gender;

    @Column(name = "BRTH_DT", length = 8)
    private String brthDt;

    @Column(name = "HP_NO", length = 20)
    private String hpNo;

    @Column(name = "H_ADDR", length = 150)
    private String hAddr;

    @Column(name = "INFO_SMS", length = 1)
    private String infoSms;

    @Column(name = "RMK", length = 4000)
    private String rmk;
}