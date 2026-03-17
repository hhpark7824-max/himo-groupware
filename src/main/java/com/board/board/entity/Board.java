package com.board.board.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "BOARD")
@Getter
@Setter
@NoArgsConstructor
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "BOARD_SEQ_GEN")
    @SequenceGenerator(name = "BOARD_SEQ_GEN", sequenceName = "BOARD_SEQ", allocationSize = 1)
    @Column(name = "BOARD_ID")
    private Long boardId;

    @Column(name = "BOARD_NAME", nullable = false, length = 100)
    private String boardName;

    @Column(name = "BOARD_DESC", length = 400)
    private String boardDesc;

    @Column(name = "USE_YN", length = 1)
    private String useYn = "Y";
}