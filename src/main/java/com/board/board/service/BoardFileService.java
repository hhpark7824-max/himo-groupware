package com.board.board.service;

import com.board.board.entity.BoardFile;
import com.board.board.repository.BoardFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoardFileService {

    private final BoardFileRepository fileRepo;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private static final long USER_MAX_FILE_SIZE =
            20L * 1024 * 1024; // 20MB

    private static final long ADMIN_MAX_FILE_SIZE =
            2L * 1024 * 1024 * 1024; // 2GB

    /* =========================
       게시글별 파일 목록
     ========================= */
    public List<BoardFile> getFiles(Long postId) {
        return fileRepo.findByPostIdOrderByFileId(postId);
    }

    public long getFileCount(Long postId) {
        return fileRepo.countByPostId(postId);
    }

    /* =========================
       파일 업로드 (ROLE 기준)
     ========================= */
    @Transactional
    public void uploadFiles(Long postId,
                            List<MultipartFile> files,
                            boolean isAdmin) throws Exception {

        if (files == null || files.isEmpty()) return;

        long maxSize = isAdmin
                ? ADMIN_MAX_FILE_SIZE
                : USER_MAX_FILE_SIZE;

        for (MultipartFile file : files) {

            if (file.isEmpty()) continue;

            String originalName = file.getOriginalFilename();
            if (originalName == null || originalName.isBlank()) continue;

            /* ===== 사이즈 제한 ===== */
            if (file.getSize() > maxSize) {
                throw new IllegalArgumentException(
                        isAdmin
                        ? "관리자는 2GB 이하 파일만 업로드 가능합니다."
                        : "일반 사용자는 20MB 이하 파일만 업로드 가능합니다."
                );
            }

            /* ===== 확장자 체크 (보안) ===== */
            String ext = "";
            int idx = originalName.lastIndexOf('.');
            if (idx > -1) {
                ext = originalName.substring(idx + 1).toLowerCase();
            }

            // 필요 시 화이트리스트 적용
            // if (!List.of("pdf","zip","docx","xlsx").contains(ext)) {
            //     throw new SecurityException("허용되지 않은 파일 형식");
            // }

            /* ===== 저장 ===== */
            String savedName = UUID.randomUUID() + "_" + originalName;
            Path path = Paths.get(uploadDir, savedName);

            Files.createDirectories(path.getParent());
            Files.copy(file.getInputStream(), path);

            BoardFile bf = new BoardFile();
            bf.setPostId(postId);
            bf.setOriginalName(originalName);
            bf.setSavedName(savedName);
            bf.setFilePath(path.toString());
            bf.setFileSize(file.getSize());
            bf.setFileExt(ext);
            bf.setUploadDt(new Date());

            fileRepo.save(bf);
        }
    }

    /* =========================
       파일 단건 조회
     ========================= */
    public BoardFile getFile(Long fileId) {
        return fileRepo.findById(fileId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "파일이 존재하지 않습니다. fileId=" + fileId
                        ));
    }

    /* =========================
       파일 단건 삭제
     ========================= */
    @Transactional
    public void deleteFile(Long fileId) {

        BoardFile bf = getFile(fileId);

        try {
            Path path = Paths.get(bf.getFilePath());
            Files.deleteIfExists(path);
        } catch (Exception e) {
            throw new RuntimeException("실파일 삭제 실패", e);
        }

        fileRepo.deleteById(fileId);
    }

    /* =========================
       게시글 삭제 시 파일 전체 삭제
     ========================= */
    @Transactional
    public void deleteFilesByPostId(Long postId) {

        List<BoardFile> list = fileRepo.findByPostIdOrderByFileId(postId);

        for (BoardFile bf : list) {
            try {
                Path path = Paths.get(bf.getFilePath());
                Files.deleteIfExists(path);
            } catch (Exception e) {
                throw new RuntimeException("실파일 삭제 실패", e);
            }
        }

        fileRepo.deleteByPostId(postId);
    }
}
