package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "ERPIHRM2AM", schema = "HIMO")
@Getter
@Setter
public class ErpDummy {

    @Id
    private String empNo;   // PK 아무거나 하나 잡아야 함 (실제 PK 아니어도 됨)

}
