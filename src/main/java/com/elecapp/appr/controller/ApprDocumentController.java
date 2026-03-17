package com.elecapp.appr.controller;

import com.elecapp.appr.domain.ApprDocument;
import com.elecapp.appr.domain.ApprStatus;
import com.elecapp.appr.service.ApprDocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/appr")
public class ApprDocumentController {

    private final ApprDocumentService documentService;

    public ApprDocumentController(ApprDocumentService documentService) {
        this.documentService = documentService;
    }

    private String getLoginUserId(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return "test_user_id"; 
        }
        return userId;
    }

    // ====================================================================
    // 1. 전자결재 홈
    // ====================================================================
    
    @GetMapping("/home")
    public String home(HttpSession session) {
        return "appr/home"; 
    }

    // ====================================================================
    // 2. 기안서 작성 (Write Form)
    // ====================================================================

    @GetMapping("/write")
    public String writeForm(Model model, HttpSession session) {
        String userId = getLoginUserId(session);
        ApprDocument newDoc = documentService.createDraft(userId); 
        model.addAttribute("doc", newDoc);
        model.addAttribute("lines", List.of()); 
        return "appr/write";
    }

    // ====================================================================
    // 3. 내 문서함 (My Documents)
    // ====================================================================

    @GetMapping("/my/drafts")
    public String myDrafts(Model model, HttpSession session) {
        String userId = getLoginUserId(session);
        List<ApprDocument> drafts = documentService.findMyDocumentsByStatus(userId, ApprStatus.DRAFT);
        model.addAttribute("documents", drafts);
        return "appr/list";
    }

    @GetMapping("/my/progress")
    public String myInProgress(Model model, HttpSession session) {
        String userId = getLoginUserId(session);

        List<ApprDocument> progress =
                documentService.findMyDocumentsByStatus(userId, ApprStatus.IN_PROGRESS);

        model.addAttribute("title", "진행 중 문서함");   
        model.addAttribute("documents", progress);

        return "appr/list";
    }


    @GetMapping("/my/completed")
    public String myCompleted(Model model, HttpSession session) {
        String userId = getLoginUserId(session);
        List<ApprDocument> completed = documentService.findMyDocumentsByStatus(userId, ApprStatus.APPROVED);
        model.addAttribute("documents", completed);
        return "appr/my-completed";
    }
    
    @GetMapping("/my/rejected")
    public String myRejected(Model model, HttpSession session) {
        String userId = getLoginUserId(session);
        List<ApprDocument> rejected = documentService.findMyDocumentsByStatus(userId, ApprStatus.REJECTED);
        model.addAttribute("documents", rejected);
        return "appr/my-rejected";
    }

    @PostMapping("/draft")
    public String saveDraft(
            @RequestParam Long id,
            @RequestParam String title,
            @RequestParam String content,
            HttpSession session
    ) {
        String userId = getLoginUserId(session);

        ApprDocument doc = documentService.getDocumentById(id);

        // 작성자 검증 (보안)
        if (!doc.getWriterId().equals(userId)) {
            throw new IllegalStateException("작성자만 수정할 수 있습니다.");
        }

        doc.setTitle(title);
        doc.setContent(content);

        documentService.saveDraft(doc);

        // 저장 후 상세 화면 or 목록으로 이동
        return "redirect:/appr/" + id;
    }

    @GetMapping("/{id}/line")
    public String selectApprovalLine(
            @PathVariable Long id,
            Model model,
            HttpSession session
    ) {
        ApprDocument doc = documentService.getDocumentById(id);
        model.addAttribute("doc", doc);
        return "appr/submit-org"; 
    }

}