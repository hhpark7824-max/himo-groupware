package com.board.board.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "BOARD_POST")
@Getter
@Setter
@NoArgsConstructor
public class BoardPost {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "BOARD_POST_SEQ_GEN")
    @SequenceGenerator(name = "BOARD_POST_SEQ_GEN", sequenceName = "BOARD_POST_SEQ", allocationSize = 1)
    @Column(name = "POST_ID")
    private Long postId;

    @Column(name = "BOARD_ID", nullable = false)
    private Long boardId;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "CONTENT", nullable = false, columnDefinition = "CLOB")
    private String content;

    @Column(name = "WRITER_ID", nullable = false, length = 50)
    private String writerId;   
    
    @Column(name = "WRITER", length = 100)
    private String writer;     // 표시용 writer

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "WRITE_DT")
    private Date writeDt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATED_AT")
    private Date updatedAt;

    @Column(name = "IS_SECRET", nullable = false)
    private boolean secret = false;

    @Column(name = "SECRET_PW", length = 100)
    private String secretPw;
}
