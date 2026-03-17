package com.board.board.repository;

import com.board.board.entity.UserBoard;
import com.board.board.entity.Board;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserBoardRepository extends JpaRepository<UserBoard, Long> {

    /* =========================
       기본 조회
     ========================= */

    List<UserBoard> findByUserId(String userId);

    Optional<UserBoard> findByUserIdAndBoardId(String userId, Long boardId);

    void deleteByUserId(String userId);

    /* =========================
       권한 존재 여부 (성능 핵심)
     ========================= */

    // READ 권한 존재 여부
    boolean existsByUserIdAndBoardIdAndReadYn(
            String userId,
            Long boardId,
            String readYn
    );

    /*
      WRITE 권한 존재 여부

      select 
        case 
          when count(*) > 0 then 1
          else 0 
        end 
      from user_board
      where 
        user_id = user_id
        and boardId = boardid
        and writeYn = writeYn
    
    */
    boolean existsByUserIdAndBoardIdAndWriteYn(
            String userId,
            Long boardId,
            String writeYn
    );

    /* =========================
       메뉴용 게시판 조회 (READ 기준)
       - 로그인 후 좌측 메뉴
       - ROLE_USER 전용
     ========================= */

    @Query("""
        SELECT b
          FROM Board b
          JOIN UserBoard ub
            ON b.boardId = ub.boardId
         WHERE ub.userId = :userId
           AND ub.readYn = 'Y'
         ORDER BY b.boardId
    """)
    List<Board> findReadableBoards(@Param("userId") String userId);
}
