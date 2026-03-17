package com.board.board.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class ErpWreq1amId implements Serializable {

    /** 요청지점 */
    @Column(name = "SAUPJANG", length = 4, nullable = false)
    private String saupjang;

    /** 요청일자 (YYYYMMDD) */
    @Column(name = "REQ_DT", length = 8, nullable = false)
    private String reqDt;

    /** 일련번호 */
    @Column(name = "SER_NO", length = 3, nullable = false)
    private String serNo;
}
