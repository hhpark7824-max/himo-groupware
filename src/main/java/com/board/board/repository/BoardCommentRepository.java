package com.board.board.repository;

import com.board.board.entity.BoardComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/*
    @Repository (생략 가능)
    public interface XxxRepository extends JpaRepository<엔티티, PK타입>
*/
public interface BoardCommentRepository extends JpaRepository<BoardComment, Long> {

    List<BoardComment> findByPostIdOrderByWriteDt(Long postId);

    // 게시글(postId)에 달린 댓글 전체 삭제
    void deleteByPostId(Long postId);
}
