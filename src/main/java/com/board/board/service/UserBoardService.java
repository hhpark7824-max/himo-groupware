package com.board.board.service;

import com.board.board.entity.UserBoard;
import com.board.board.repository.UserBoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserBoardService {

    private final UserBoardRepository userBoardRepository;

    /* =========================
       사용자 게시판 권한 조회
     ========================= */
    public java.util.List<UserBoard> getUserBoards(String userId) {
        return userBoardRepository.findByUserId(userId);
    }

    /* =========================
       사용자 게시판 권한 저장
       READ / WRITE 분리
     ========================= */
    @Transactional
    public void saveUserBoardPermissions(
            String userId,
            Set<Long> readBoardIds,
            Set<Long> writeBoardIds
    ) {

        // 기존 권한 삭제
        userBoardRepository.deleteByUserId(userId);

        // 핵심: Hibernate 1차 캐시 정리
        userBoardRepository.flush();

        // READ 기준으로 재생성
        for (Long boardId : readBoardIds) {

            UserBoard ub = new UserBoard();
            ub.setUserId(userId);
            ub.setBoardId(boardId);
            ub.setReadYn("Y");
            ub.setWriteYn(writeBoardIds.contains(boardId) ? "Y" : "N");

            userBoardRepository.save(ub);
        }
    }

    /** 권한 저장(삭제 후 Insert) */
    @Transactional   // 삭제/저장은 트랜잭션 안에서 실행돼야 한다!
    public void saveUserBoards(String userId, List<Long> boardIds) {

        // 기존 권한 삭제
        userBoardRepository.deleteByUserId(userId);

        // 아무 체크도 안 한 경우 → 빈 리스트 처리
        if (boardIds == null) {
            return;
        }

        // 새 권한 저장
        for (Long boardId : boardIds) {
            UserBoard ub = new UserBoard();
            ub.setUserId(userId);
            ub.setBoardId(boardId);
            ub.setReadYn("Y");
            userBoardRepository.save(ub);
        }
    }
}
