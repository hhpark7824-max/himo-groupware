package com.board.board.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DownloaderController {

    @GetMapping("/downloader")
    public String downloaderHome(Model model) {
        model.addAttribute("title", "다운로더");
        model.addAttribute("category", "home");
        return "menu/downloader_home";
    }

    @GetMapping("/downloader/program")
    public String downloaderProgram(Model model) {
        model.addAttribute("title", "다운로더 - 프로그램");
        model.addAttribute("category", "program");
        return "menu/downloader_program";
    }

    @GetMapping("/downloader/manual")
    public String downloaderManual(Model model) {
        model.addAttribute("title", "다운로더 - 매뉴얼");
        model.addAttribute("category", "manual");
        return "menu/downloader_manual";
    }

    @GetMapping("/downloader/document")
    public String downloaderDocument(Model model) {
        model.addAttribute("title", "다운로더 - 문서");
        model.addAttribute("category", "document");
        return "menu/downloader_document";
    }

    @GetMapping("/downloader/edu")
    public String downloaderEdu(Model model) {
        model.addAttribute("title", "다운로더 - 교육실");
        model.addAttribute("category", "edu");
        return "menu/downloader_edu";
    }

    @GetMapping("/downloader/video")
    public String downloaderVideo(Model model) {
        model.addAttribute("title", "다운로더 - 영상자료");
        model.addAttribute("category", "video");
        return "menu/downloader_video";
    }

    @GetMapping("/downloader/venture")
    public String downloaderVenture(Model model) {
        model.addAttribute("title", "다운로더 - 사내벤처");
        model.addAttribute("category", "venture");
        return "menu/downloader_venture";
    }
}