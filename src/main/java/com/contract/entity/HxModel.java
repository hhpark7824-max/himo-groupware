package com.contract.entity;

import javax.persistence.*;
import lombok.*;

@Entity
@Table(name = "HX_MODEL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HxModel {

    @Id
    @Column(name = "MODEL_NO", length = 20)
    private String modelNo;

    @Column(name = "MODEL_NAME", length = 50)
    private String modelName;

    @Column(name = "MODEL_GUBUN", length = 4)
    private String modelGubun;

    @Column(name = "RCMO_ABLE", length = 1)
    private String rcmoAble;  // RC모 가능 여부 (Y/N)

    @Column(name = "MODEL_GRADE", length = 1)
    private String modelGrade; // 등급 (A:일반, B:고급 등)

    @Column(name = "MODEL_TYPE", length = 1)
    private String modelType;  // S(부분), A(전체)

    @Column(name = "MODEL_USE_YN", length = 1)
    private String modelUseYn;
}