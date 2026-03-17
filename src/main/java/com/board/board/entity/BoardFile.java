package com.board.board.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "BOARD_FILE")
@Getter
@Setter
public class BoardFile {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "board_file_seq"
    )
    @SequenceGenerator(
        name = "board_file_seq",
        sequenceName = "BOARD_FILE_SEQ",
        allocationSize = 1
    )
    @Column(name = "FILE_ID", nullable = false)
    private Long fileId;

    /* =========================
       게시글 FK
     ========================= */
    @Column(name = "POST_ID", nullable = false)
    private Long postId;

    /* =========================
       파일 이름
     ========================= */
    @Column(name = "ORIGINAL_NAME", nullable = false, length = 255)
    private String originalName;

    @Column(name = "SAVED_NAME", nullable = false, length = 255)
    private String savedName;

    /* =========================
       파일 경로
     ========================= */
    @Column(name = "FILE_PATH", nullable = false, length = 500)
    private String filePath;

    /* =========================
       기타
     ========================= */
    @Column(name = "FILE_SIZE")
    private Long fileSize;

    @Column(name = "FILE_EXT", length = 20)
    private String fileExt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPLOAD_DT")
    private Date uploadDt;
}
