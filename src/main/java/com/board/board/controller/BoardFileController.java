package com.board.board.controller;

import com.board.board.entity.BoardFile;
import com.board.board.entity.BoardPost;
import com.board.board.service.BoardFileService;
import com.board.board.service.BoardPostService;
import com.board.board.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/board/file")
public class BoardFileController {

    private final BoardFileService fileService;
    private final BoardPostService postService;
    private final BoardService boardService;

    /* =========================
       파일 업로드
     ========================= */
    @PostMapping("/upload")
    public String uploadFiles(@RequestParam Long postId,
                            @RequestParam(required = false) List<MultipartFile> files,
                            Authentication auth) throws Exception {

        BoardPost post = postService.getPost(postId);
        if (post == null) {
            throw new RuntimeException("게시글 없음");
        }

        String userId = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        // 관리자 or 작성자만 업로드 가능
        if (!isAdmin && !userId.equals(post.getWriterId())) {
            throw new RuntimeException("파일 업로드 권한 없음");
        }

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일을 선택하세요");
        }

        // ★ 핵심 수정 포인트
        fileService.uploadFiles(postId, files, isAdmin);

        return "redirect:/board/post/" + postId;
    }


    /* =========================
       파일 삭제
     ========================= */
    @PostMapping("/delete/{fileId}")
    public String deleteFile(@PathVariable Long fileId,
                             @RequestParam Long postId,
                             Authentication auth) throws Exception {

        BoardPost post = postService.getPost(postId);
        if (post == null) {
            throw new RuntimeException("게시글 없음");
        }

        String userId = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        // 관리자 or 작성자만
        if (!isAdmin && !userId.equals(post.getWriterId())) {
            throw new RuntimeException("파일 삭제 권한 없음");
        }

        fileService.deleteFile(fileId);
        return "redirect:/board/post/" + postId;
    }

    /* =========================
       파일 다운로드
     ========================= */
    @GetMapping("/download/{fileId}")
    @ResponseBody
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId,
                                                 Authentication auth) throws Exception {

        BoardFile file = fileService.getFile(fileId);
        if (file == null) {
            throw new RuntimeException("파일 없음");
        }

        BoardPost post = postService.getPost(file.getPostId());
        if (post == null) {
            throw new RuntimeException("게시글 없음");
        }

        String userId = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        // READ 권한 체크 (관리자도 통과)
        if (!isAdmin &&
                !boardService.canRead(userId, post.getBoardId(), "ROLE_USER")) {
            throw new RuntimeException("다운로드 권한 없음");
        }

        // filePath 그대로 사용
        Path path = Paths.get(file.getFilePath());
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("실제 파일이 존재하지 않습니다.");
        }

        String encodedName = URLEncoder.encode(
                file.getOriginalName(),
                StandardCharsets.UTF_8
        ).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedName + "\"")
                .body(resource);
    }
}
