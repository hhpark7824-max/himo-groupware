package com.contract.entity;

import javax.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "HX_ITEM")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HxItem {

    @Id
    @Column(name = "ITEM_CODE", length = 30)
    private String itemCode;

    @Column(name = "ITEM_NAME", length = 70)
    private String itemName;

    @Column(name = "ITEM_COLOR_NAME", length = 70)
    private String itemColorName;

    @Column(name = "ITEM_CAP_SIZE", length = 70)
    private String itemCapSize;

    @Column(name = "ITEM_CURAMT")
    private BigDecimal itemCurAmt; // 판매단가

    @Column(name = "PART_OPTION", length = 10)
    private String partOption;

    @Column(name = "ITEM_USE_YN", length = 1)
    private String itemUseYn;
}