package com.board.board.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Getter
@Setter
@EqualsAndHashCode
@Embeddable
public class ErpWpdt1bmId implements Serializable {

    @Column(name = "ODER_NO", length = 13)
    private String oderNo;

    @Column(name = "IO_DT", length = 8)
    private String ioDt;

    @Column(name = "SAUPJANG", length = 4)
    private String saupjang;

    @Column(name = "IO_GUBN", length = 1)
    private String ioGubn;
}
