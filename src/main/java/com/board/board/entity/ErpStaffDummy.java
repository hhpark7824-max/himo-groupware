// com.board.board.entity.ErpStaffDummy.java
package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "ERPSTAFF")
@Getter
@Setter
public class ErpStaffDummy {

    @Id
    @Column(name = "STAFF_ID")
    private String staffId;

    // 실제로 안 써도 되지만, JPA 안정성 위해 1개 정도는 둔다
    @Column(name = "STAFF_NAME")
    private String staffName;
}
