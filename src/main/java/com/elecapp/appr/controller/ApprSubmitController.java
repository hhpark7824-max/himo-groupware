package com.elecapp.appr.controller;

import com.elecapp.appr.domain.ApprDocument;
import com.elecapp.appr.domain.ApprLine;
import com.elecapp.appr.service.ApprApprovalService;
import com.elecapp.appr.service.ApprDocumentService;
import com.elecapp.appr.service.ApprLineItem;
//import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
//import java.util.Optional; // Optional 임포트 추가

@Controller
@RequestMapping("/appr")
public class ApprSubmitController {

    private final ApprDocumentService documentService;
    private final ApprApprovalService approvalService;
    
    // JSON 처리를 위한 ObjectMapper를 필드로 초기화
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApprSubmitController(ApprDocumentService documentService, ApprApprovalService approvalService) {
        this.documentService = documentService;
        this.approvalService = approvalService;
    }
    
    // 

    // ====================================================================
    // 1. 문서 임시 저장 (Draft/Save)
    // ====================================================================

    @PostMapping("/save")
    public String saveDocument(@ModelAttribute ApprDocument doc, RedirectAttributes rttr) {
        documentService.saveDraft(doc);
        rttr.addFlashAttribute("message", "문서가 임시 저장되었습니다.");
        return "redirect:/appr/my/drafts"; 
    }

    // ====================================================================
    // 2. 문서 상신 (Submit)
    // ====================================================================

    /**
     * @설명: 분리된 폼 필드(approverId, lineType, stepNo 리스트)를 받아 문서를 상신합니다.
     */
    @PostMapping("/submit")
    public String submitDocument(
            @ModelAttribute ApprDocument doc,
            @RequestParam("approverId") List<String> approverIds,
            @RequestParam("lineType") List<String> lineTypes,
            @RequestParam("stepNo") List<Integer> stepNos,
            RedirectAttributes rttr) {

        // 1. 입력 리스트 크기 검증
        if (approverIds.size() != lineTypes.size() || approverIds.size() != stepNos.size()) {
             throw new IllegalArgumentException("결재선 정보가 불완전합니다. 리스트 크기가 일치하지 않습니다.");
        }
        
        // 2. 결재자 존재 여부 검증 (수정/개선)
        // 결재 타입이 'APPROVER'인 항목이 최소 하나는 있는지 확인
        boolean hasApprover = lineTypes.stream()
            .anyMatch(type -> type.toUpperCase(Locale.ROOT).equals("APPROVER"));
            
        if (!hasApprover) {
             throw new IllegalArgumentException("결재자가 포함되지 않은 문서는 상신할 수 없습니다.");
        }
        
        // 3. 문서 내용 업데이트
        documentService.updateDocumentContent(doc);

        // 4. 결재선 데이터 객체화 및 타입 일관성 확보
        List<ApprLine> lines = new ArrayList<>();
        
        for (int i = 0; i < approverIds.size(); i++) {
            ApprLine line = new ApprLine();
            line.setDocumentId(doc.getId());
            line.setApproverId(approverIds.get(i));
            
            // 타입 문자열을 대문자로 변환하여 저장
            line.setType(lineTypes.get(i).toUpperCase(Locale.ROOT));
            line.setStepNo(stepNos.get(i));
            lines.add(line);
        }

        // 5. 상신 처리
        approvalService.submitWithFullLine(doc.getId(), lines);
        
        rttr.addFlashAttribute("message", "문서가 정상적으로 상신되었습니다.");
        return "redirect:/appr/my/progress"; 
    }

    /**
     * @설명: JSON 형태의 결재선 정보(finalApproversJson)를 받아 임시 문서를 최종 상신합니다.
     */
    @PostMapping("/{id}/submit")
    public String submitDocument(
            @PathVariable Long id,
            @RequestParam("finalApprovers") String finalApproversJson,
            @RequestParam String title,
            @RequestParam String content,
            RedirectAttributes rttr
    ) throws IOException {

        // 1. 문서 갱신
        ApprDocument doc = documentService.getDocumentById(id);
        doc.setTitle(title);
        doc.setContent(content);
        documentService.updateDocumentContent(doc);

        // 2. JSON → DTO
        List<ApprLineItem> items =
                objectMapper.readValue(finalApproversJson,
                        new TypeReference<List<ApprLineItem>>() {});

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("결재선이 비어 있습니다.");
        }

        // 3. 서버 기준으로 step 재부여
        List<ApprLine> lines = new ArrayList<>();
        int stepNo = 1;

        for (ApprLineItem item : items) {
            ApprLine line = new ApprLine();
            line.setDocumentId(id);
            line.setApproverId(item.getUserId());
            line.setType(item.getType().toUpperCase(Locale.ROOT)); // APPROVER / COLLABORATOR / REFER
            line.setStepNo(stepNo++);                              
            lines.add(line);
        }

        // 4. 상신
        approvalService.submitWithFullLine(id, lines);

        rttr.addFlashAttribute("message", "문서가 정상적으로 상신되었습니다.");
        return "redirect:/appr/" + id;
    }

}