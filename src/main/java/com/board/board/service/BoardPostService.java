package com.board.board.service;

import com.board.board.entity.BoardPost;
import com.board.board.repository.BoardPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class BoardPostService {

    private static final int PAGE_SIZE = 20;

    private final BoardPostRepository postRepo;
    private final BoardCommentService commentService;
    private final BoardFileService fileService;

    /* =========================
       게시글 목록 (기본)
       - 기존 코드 호환용
     ========================= */
    public Page<BoardPost> getPosts(Long boardId, int page) {

        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        return postRepo.findByBoardIdOrderByWriteDtDesc(boardId, pageable);
    }

    /* =========================
       게시글 목록 + 검색
     ========================= */
    public Page<BoardPost> getPosts(Long boardId,
                                    int page,
                                    String type,
                                    String keyword) {

        /*
            page 번째 페이지에서 한 페이지에 PAGE_SIZE 개만 가져와 
            예를 들어, page = 2, PAGE_SIZE = 20
            
            Pageable 객체 안에는 
               pageNumber   = 2
               pageSize     = 20
               offset       = 40 (2 * 20)
               sort         = 없음 또는 정렬 정보
               
            JPA 가 만들어서 DB 로 전송되는 SQL
               select *
               from board_post
               where board_id = 3
               order by write_dt desc
               limit 20 offset 40;
        */ 
        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        // 검색어 없음 --> 전체 목록
        if (!StringUtils.hasText(keyword)) {
            return postRepo.findByBoardIdOrderByWriteDtDesc(boardId, pageable);
        }

        return switch (type) {
            case "title" ->
                    postRepo.searchByTitle(boardId, keyword, pageable);
            case "writer" ->
                    postRepo.searchByWriter(boardId, keyword, pageable);
            case "content" ->
                    postRepo.searchByContent(boardId, keyword, pageable);
            default ->
                    postRepo.searchAll(boardId, keyword, pageable);
        };
    }

    /* =========================
       게시글 단건 조회
     ========================= */
    public BoardPost getPost(Long postId) {
        return postRepo.findById(postId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "게시글이 존재하지 않습니다. postId=" + postId
                        ));
    }

    /* =========================
       게시글 저장
     ========================= */
    public BoardPost save(BoardPost post) {
        return postRepo.save(post);
    }

    /* =========================
       게시글 삭제
       - 파일 → 댓글 → 게시글
       - 트랜잭션 보장
     ========================= */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long postId) throws Exception {

        BoardPost post = getPost(postId);

        // 1. 첨부파일 삭제
        fileService.deleteFilesByPostId(postId);

        // 2. 댓글 삭제
        commentService.deleteByPostId(postId);

        // 3. 게시글 삭제
        postRepo.delete(post);
    }
}
