package com.board.board.service;

import com.board.board.entity.BoardComment;
import com.board.board.repository.BoardCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardCommentService {

    private final BoardCommentRepository commentRepo;

    /* =========================
       게시글별 댓글 목록
     ========================= */
    public List<BoardComment> getComments(Long postId) {
        return commentRepo.findByPostIdOrderByWriteDt(postId);
    }

    /* =========================
        댓글 단건 조회 (추가)
       - 댓글 삭제/권한 체크용
     ========================= */
    public BoardComment getComment(Long commentId) {
        return commentRepo.findById(commentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("댓글이 존재하지 않습니다. id=" + commentId)
                );
    }

    /* =========================
       댓글 저장
     ========================= */
    public BoardComment save(BoardComment comment) {
        // writeDt는 여기서만 세팅 (Controller 중복 제거 권장)
        if (comment.getWriteDt() == null) {
            comment.setWriteDt(new Date());
        }
        return commentRepo.save(comment);
    }

    /* =========================
       댓글 삭제 (단건)
     ========================= */
    public void delete(Long commentId) {
        commentRepo.deleteById(commentId);
    }

    /* =========================
       게시글 삭제 시 댓글 일괄 삭제
     ========================= */
    public void deleteByPostId(Long postId) {
        commentRepo.deleteByPostId(postId);
    }
}
