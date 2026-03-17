package com.board.board.repository;

import com.board.board.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoardRepository extends JpaRepository<Board, Long> {

    /* =========================
       boardId 목록으로 게시판 조회
       (기존 코드 호환용)
     ========================= */
    List<Board> findByBoardIdIn(List<Long> boardIds);

    /* =========================
       사용자 READ 권한 기준 게시판 목록
     ========================= */
    @Query("""
        select b
        from Board b
        where b.boardId in (
            select ub.boardId
            from UserBoard ub
            where ub.userId = :userId
              and ub.readYn = 'Y'
        )
        and b.boardId not in :excludeIds
    """)
    List<Board> findBoardsReadableByUser(
            @Param("userId") String userId,
            @Param("excludeIds") List<Long> excludeIds
    );

    @Query("""
        select b
        from Board b
        where b.boardId in (
            select ub.boardId
            from UserBoard ub
            where ub.userId = :userId
              and ub.readYn = 'Y'
        )
    """)
    List<Board> findBoardsReadableByUserNoExclude(@Param("userId") String userId);

    /* =========================
       관리자용: 검색 + 사용여부 필터 + 페이징
       - q: boardName / boardDesc LIKE 검색
       - useYn: null이면 전체, 'Y'/'N'이면 필터
     ========================= */
    @Query("""
        select b from Board b
        where (:useYn is null or b.useYn = :useYn)
          and (
               :q is null
               or lower(b.boardName) like lower(concat('%', :q, '%'))
               or lower(b.boardDesc) like lower(concat('%', :q, '%'))
          )
    """)
    Page<Board> searchAdminBoards(@Param("q") String q,
                                 @Param("useYn") String useYn,
                                 Pageable pageable);




    @Query("""
        select b
        from Board b
        where b.useYn = 'Y'
          and (
              :q = '' 
              or lower(b.boardName) like lower(concat('%', :q, '%'))
              or lower(b.boardDesc) like lower(concat('%', :q, '%'))
          )
        order by b.boardId desc
    """)
    Page<Board> searchActiveBoards(@Param("q") String q, Pageable pageable);

}