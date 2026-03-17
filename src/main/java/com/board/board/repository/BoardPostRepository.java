package com.board.board.repository;

import com.board.board.entity.BoardPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/*
    @Repository 생략 가능
*/
public interface BoardPostRepository extends JpaRepository<BoardPost, Long> {

    /* =========================
       게시글 전체 목록
     ========================= */
    Page<BoardPost> findByBoardIdOrderByWriteDtDesc(Long boardId, Pageable pageable);

    /* =========================
       제목 검색
     ========================= */
    @Query("""
        SELECT p
        FROM BoardPost p
        WHERE p.boardId = :boardId
          AND LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY p.writeDt DESC
    """)
    Page<BoardPost> searchByTitle(@Param("boardId") Long boardId,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);

    /* =========================
       작성자 검색
     ========================= */
    @Query("""
        SELECT p
        FROM BoardPost p
        WHERE p.boardId = :boardId
          AND LOWER(p.writer) LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY p.writeDt DESC
    """)
    Page<BoardPost> searchByWriter(@Param("boardId") Long boardId,
                                   @Param("keyword") String keyword,
                                   Pageable pageable);

    /* =========================
       내용 검색
     ========================= */
    @Query("""
        SELECT p
        FROM BoardPost p
        WHERE p.boardId = :boardId
          AND LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY p.writeDt DESC
    """)
    Page<BoardPost> searchByContent(@Param("boardId") Long boardId,
                                    @Param("keyword") String keyword,
                                    Pageable pageable);

    /* =========================
       제목 + 작성자 + 내용 통합 검색
     ========================= */
    @Query("""
        SELECT p
        FROM BoardPost p
        WHERE p.boardId = :boardId
          AND (
               LOWER(p.title)   LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(p.writer)  LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
        ORDER BY p.writeDt DESC
    """)
    Page<BoardPost> searchAll(@Param("boardId") Long boardId,
                              @Param("keyword") String keyword,
                              Pageable pageable);
}
