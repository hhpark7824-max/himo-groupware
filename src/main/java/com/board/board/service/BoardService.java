package com.board.board.service;

import com.board.board.entity.Board;
import com.board.board.repository.BoardRepository;
import com.board.board.repository.UserBoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepo;
    private final UserBoardRepository userBoardRepo;

    /* =========================
       전체 게시판 (관리자용 / non-page)
     ========================= */
    public List<Board> getAllBoards() {
        return boardRepo.findAll();
    }

    /* =========================
       관리자용: 검색 + 페이징
     ========================= */
    public Page<Board> getBoardsAdmin(String q, String useYn, Pageable pageable) {
        String keyword = (q == null || q.trim().isEmpty()) ? null : q.trim();
        String use = (useYn == null || useYn.isBlank() || "ALL".equalsIgnoreCase(useYn)) ? null : useYn;
        return boardRepo.searchAdminBoards(keyword, use, pageable);
    }

    /* =========================
       게시판 단건 조회
     ========================= */
    public Board getBoard(Long boardId) {
        return boardRepo.findById(boardId).orElse(null);
    }

    /* =========================
       사용자별 게시판 목록 (READ 기준)
     ========================= */
    public List<Board> getBoardsForUser(String userId, String role) {

        // 관리자 → 전체 게시판
        if ("ROLE_ADMIN".equals(role)) {
            return boardRepo.findAll();
        }

        List<Long> excludeIds = List.of(
                61L, 62L, 63L, 64L,
                65L, 66L, 67L, 68L,
                69L, 70L, 71L, 72L,
                73L, 74L, 75L, 76L
        );

        return boardRepo.findBoardsReadableByUser(userId, excludeIds);
    }

    /* =========================
       READ 권한 체크
     ========================= */
    public boolean canRead(String userId, Long boardId, String role) {

        // 관리자 예외
        if ("ROLE_ADMIN".equals(role)) {
            return true;
        }

        return userBoardRepo.existsByUserIdAndBoardIdAndReadYn(
                userId,
                boardId,
                "Y"
        );
    }

    /* =========================
       WRITE 권한 체크
     ========================= */
    public boolean canWrite(String userId, Long boardId, String role) {

        // 1. 관리자는 무조건 가능
        if ("ROLE_ADMIN".equals(role)) {
            return true;
        }

        // 2. 사용자-게시판 매핑 테이블 기준 WRITE 권한 체크
        return userBoardRepo.existsByUserIdAndBoardIdAndWriteYn(
                userId,
                boardId,
                "Y"
        );
    }

    /* =========================
       게시판 저장(생성/수정)
     ========================= */
    @Transactional
    public void saveBoard(Board board) {
        boardRepo.save(board);
    }

    /* =========================
       게시판 삭제
     ========================= */
    @Transactional
    public void deleteBoard(Long boardId) {
        boardRepo.deleteById(boardId);
    }


     public Page<Board> findBoardsForAdminHome(String q, Pageable pageable) {
        String keyword = (q == null) ? "" : q.trim();
        return boardRepo.searchActiveBoards(keyword, pageable);
    }
}