package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "ERPWMGT4AM")
public class ErpWmgt4am {

    @Id
    @Column(name = "ODER_NO", length = 13)
    private String oderNo;

    @Column(name = "TAKEOV_DT", length = 8)
    private String takeovDt;
}
