package com.board.board.repository;

import com.board.board.entity.BoardFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BoardFileRepository extends JpaRepository<BoardFile, Long> {

    /* 게시글별 파일 목록 */
    List<BoardFile> findByPostIdOrderByFileId(Long postId);

    /* 게시글 삭제 시 파일 일괄 삭제 */
    @Modifying
    @Transactional
    void deleteByPostId(Long postId);

    // 추가: 게시글별 파일 개수
    long countByPostId(Long postId);
}
