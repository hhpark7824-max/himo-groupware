package com.board.board.service;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

@Service
public class FtpService {

    // === ERP BA0011 기준 ===
    private static final String HOST = "61.43.149.130";
    private static final String USER = "himo";
    private static final String PASS = "geo^6305";

    public void upload(File localFile, String remoteDir, String fileName) {

        if (!localFile.exists()) {
            throw new IllegalStateException(
                    "업로드할 파일이 존재하지 않습니다: " + localFile.getAbsolutePath()
            );
        }

        FTPClient ftp = new FTPClient();

        try (FileInputStream fis = new FileInputStream(localFile)) {

            /* =========================
               1. CONNECT
             ========================= */
            ftp.setConnectTimeout(5000);
            ftp.setDataTimeout(5000);
            ftp.connect(HOST);

            /* =========================
               2. ENCODING (중요)
             ========================= */
            ftp.setControlEncoding(StandardCharsets.UTF_8.name());

            if (!ftp.login(USER, PASS)) {
                throw new RuntimeException("FTP 로그인 실패");
            }

            /* =========================
               3. MODE (PowerBuilder 동일)
             ========================= */
            ftp.enterLocalPassiveMode();               // Passive
            ftp.setFileType(FTP.BINARY_FILE_TYPE);     // 전송모드 73

            /* =========================
               4. 디렉토리 생성
             ========================= */
            ensureDirectoryExists(ftp, remoteDir);

            /* =========================
               5. 절대경로 업로드 (핵심)
             ========================= */
            String remotePath = remoteDir + "/" + fileName;

            boolean ok = ftp.storeFile(remotePath, fis);
            if (!ok) {
                throw new RuntimeException(
                        "FTP 업로드 실패: " + remotePath +
                        " / reply=" + ftp.getReplyString()
                );
            }

        } catch (Exception e) {
            throw new RuntimeException("FTP 업로드 오류", e);
        } finally {
            try {
                if (ftp.isConnected()) {
                    ftp.logout();
                    ftp.disconnect();
                }
            } catch (Exception ignored) {}
        }
    }

    /**
     * /Disuse_order/Sign/2026-01
     * 단계별 디렉토리 생성 (PHP/PowerBuilder 동일)
     */
    private void ensureDirectoryExists(FTPClient ftp, String dir) throws Exception {

        String[] paths = dir.split("/");
        String current = "";

        for (String p : paths) {
            if (p.isEmpty()) continue;

            current += "/" + p;

            // 이미 있으면 무시, 없으면 생성
            if (!ftp.changeWorkingDirectory(current)) {
                boolean created = ftp.makeDirectory(current);
                if (!created) {
                    throw new RuntimeException(
                            "FTP 디렉토리 생성 실패: " + current +
                            " / reply=" + ftp.getReplyString()
                    );
                }
            }
        }
    }
}
