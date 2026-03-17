package com.board.board.entity;

import lombok.*;
import javax.persistence.*;
@Entity
@Table(name = "USER_BOARD", schema = "HIMO")
@Getter @Setter
public class UserBoard {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "USER_BOARD_SEQ_GEN"
    )
    @SequenceGenerator(
        name = "USER_BOARD_SEQ_GEN",
        sequenceName = "USER_BOARD_SEQ",
        allocationSize = 1
    )
    private Long id;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "BOARD_ID")
    private Long boardId;

    @Column(name = "READ_YN")
    private String readYn;

    @Column(name = "WRITE_YN")
    private String writeYn;
}
