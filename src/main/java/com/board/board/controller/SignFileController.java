package com.board.board.controller;

import com.board.board.entity.OrderSign;
import com.board.board.repository.OrderSignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.File;

@Controller
@RequiredArgsConstructor
public class SignFileController {

    private final OrderSignRepository orderSignRepository;

    /**
     * 서명 이미지 보기
     * 예: /sign/file/123
     */
    @GetMapping("/sign/file/{signId}")
    public ResponseEntity<FileSystemResource> viewSignImage(
            @PathVariable Long signId
    ) {
        OrderSign sign = orderSignRepository.findById(signId)
                .orElseThrow(() -> new IllegalArgumentException("서명 데이터 없음"));

        File file = new File(sign.getSignFilePath());

        if (!file.exists()) {
            throw new IllegalStateException("서명 파일이 서버에 없습니다.");
        }

        FileSystemResource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }
}
