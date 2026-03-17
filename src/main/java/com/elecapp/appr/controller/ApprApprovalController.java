package com.elecapp.appr.controller;

import com.elecapp.appr.domain.ApprLine;
import com.elecapp.appr.domain.ApprLineStatus;
import com.elecapp.appr.service.ApprApprovalService;
import com.elecapp.appr.service.ApprDocumentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/appr")
public class ApprApprovalController {

    private final ApprApprovalService approvalService;
    private final ApprDocumentService documentService;

    // 결재선 타입 상수
    private static final String REFERRER = "REFERRER";
    private static final String COLLABORATOR = "COLLABORATOR";

    public ApprApprovalController(ApprApprovalService approvalService, ApprDocumentService documentService) {
        this.approvalService = approvalService;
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
    // 1. 결재함: 결재 대기 + 협조 대기
    // ====================================================================
    @GetMapping("/approve-box")
    public String approveBox(Model model, HttpSession session) {
        String userId = getLoginUserId(session);

        List<ApprLine> pendingApprovals =
                approvalService.findPendingTasks(userId, ApprLineStatus.PENDING);

        List<ApprLine> pendingCollaborations =
                approvalService.findPendingTasks(userId, ApprLineStatus.COLLAB_PENDING);

        pendingApprovals.addAll(pendingCollaborations);

        // 문서 제목 표시용
        pendingApprovals.forEach(line ->
                line.setDocument(documentService.getDocumentById(line.getDocumentId()))
        );

        model.addAttribute("loginUserId", userId);
        model.addAttribute("tasks", pendingApprovals);
        return "appr/approve-box";
    }

    // ====================================================================
    // 2. 참조함
    // ====================================================================
    @GetMapping("/referrer-box")
    public String referrerBox(Model model, HttpSession session) {
        String userId = getLoginUserId(session);

        List<ApprLine> tasks =
                approvalService.findReferrerOrCollaboratorTasks(userId, REFERRER);

        tasks.forEach(line ->
                line.setDocument(documentService.getDocumentById(line.getDocumentId()))
        );

        model.addAttribute("loginUserId", userId);
        model.addAttribute("tasks", tasks);
        return "appr/referrer-box";
    }

    // ====================================================================
    // 3. 협조함
    // ====================================================================
    @GetMapping("/collaborator-box")
    public String collaboratorBox(Model model, HttpSession session) {
        String userId = getLoginUserId(session);

        List<ApprLine> tasks =
                approvalService.findReferrerOrCollaboratorTasks(userId, COLLABORATOR);

        tasks.forEach(line ->
                line.setDocument(documentService.getDocumentById(line.getDocumentId()))
        );

        model.addAttribute("loginUserId", userId);
        model.addAttribute("tasks", tasks);
        return "appr/collaborator-box";
    }

    // ====================================================================
    // 4. 문서 상세
    // ====================================================================
    @GetMapping("/{documentId:\\d+}")
    public String showDocumentDetail(
            @PathVariable Long documentId,
            Model model,
            HttpSession session
    ) {
        System.out.println("### DETAIL CONTROLLER ENTER: " + documentId);

        String userId = getLoginUserId(session);

        model.addAttribute("doc", documentService.getDocumentById(documentId));

        List<ApprLine> lines = approvalService.getLines(documentId);
        model.addAttribute("lines", lines);
        model.addAttribute("hasLines", !lines.isEmpty());

        approvalService.findMyPendingLine(documentId, userId)
                .ifPresent(line -> model.addAttribute("myLine", line));

        return "appr/detail";
    }

    // ====================================================================
    // 5. 결재 처리
    // ====================================================================
    @PostMapping("/approve/{lineId}")
    public String approve(@PathVariable Long lineId,
                          @RequestParam(required = false, defaultValue = "") String comment,
                          HttpSession session) {
        String approverId = getLoginUserId(session);

        approvalService.approve(lineId, approverId, comment);

        Long documentId = approvalService.getDocumentIdByLineId(lineId);
        return "redirect:/appr/" + documentId;
    }

    @PostMapping("/reject/{lineId}")
    public String reject(@PathVariable Long lineId,
                         @RequestParam(required = false, defaultValue = "") String comment,
                         HttpSession session) {
        String approverId = getLoginUserId(session);

        approvalService.reject(lineId, approverId, comment);

        Long documentId = approvalService.getDocumentIdByLineId(lineId);
        return "redirect:/appr/" + documentId;
    }

    // ====================================================================
    // 6. 협조 완료
    // ====================================================================
    @PostMapping("/collaborate/{lineId}/complete")
    public String completeCollaboration(@PathVariable Long lineId,
                                        @RequestParam(required = false, defaultValue = "") String comment,
                                        HttpSession session) {
        String collaboratorId = getLoginUserId(session);

        approvalService.completeCollaboration(lineId, collaboratorId, comment);

        Long documentId = approvalService.getDocumentIdByLineId(lineId);
        return "redirect:/appr/" + documentId;
    }

    // ====================================================================
    // 7. 참조 완료
    // ====================================================================
    @PostMapping("/reference/{lineId}/complete")
    public String completeReference(@PathVariable Long lineId,
                                    @RequestParam(required = false, defaultValue = "") String comment,
                                    HttpSession session) {
        String referrerId = getLoginUserId(session);

        approvalService.completeReference(lineId, referrerId, comment);

        return "redirect:/appr/referrer-box";
    }
}
