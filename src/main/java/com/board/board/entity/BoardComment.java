package com.board.board.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "BOARD_COMMENT")
@Getter
@Setter
@NoArgsConstructor
public class BoardComment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "BOARD_COMMENT_SEQ_GEN")
    @SequenceGenerator(name = "BOARD_COMMENT_SEQ_GEN", sequenceName = "BOARD_COMMENT_SEQ", allocationSize = 1)
    @Column(name = "COMMENT_ID")
    private Long commentId;

    @Column(name = "POST_ID", nullable = false)
    private Long postId;

    @Column(name = "WRITER_ID", nullable = false, length = 50)
    private String writerId;  

    @Column(name = "WRITER", length = 100)
    private String writer;

    @Column(name = "CONTENT", nullable = false, length = 1000)
    private String content;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "WRITE_DT")
    private Date writeDt;
}