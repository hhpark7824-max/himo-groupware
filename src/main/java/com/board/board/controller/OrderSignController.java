package com.board.board.controller;

import com.board.board.dto.ConfirmUserDto;
import com.board.board.dto.OrderDetailDto;
import com.board.board.dto.OrderSignResultDto;
import com.board.board.dto.SignSaveRequest;
import com.board.board.mapper.OrderSignMapper;
import com.board.board.repository.ErpCustomerRepository;
import com.board.board.repository.ErpOrderRepository;
import com.board.board.service.OrderSignService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import com.board.board.dto.CustomerRowDto;

@Controller
@RequestMapping("/sign")
@RequiredArgsConstructor
public class OrderSignController {

    private final OrderSignService orderSignService;
    private final OrderSignMapper orderSignMapper;


    @GetMapping("/customer")
    public String customerSignHome(Model model) {
        model.addAttribute("title", "고객서명확인");
        model.addAttribute("category", "home");
        return "sign/sign_home.html";
    }
    
   @GetMapping("/receive")
    public String receive(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String mbsNo,
            HttpServletRequest request,
            Model model) {
        prepareConfirmUsers(request, model);
        return commonPage("RECEIVE", "오더 인수 싸인", keyword, mbsNo, request, model);
    }

    @GetMapping("/discard")
    public String discard(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String mbsNo,
            HttpServletRequest request,
            Model model) {
        prepareConfirmUsers(request, model);
        return commonPage("DISCARD", "오더 폐기 싸인", keyword, mbsNo, request, model);
    }

    private void prepareConfirmUsers(HttpServletRequest request, Model model) {

        String loginUser = (String) request.getSession().getAttribute("userId");
        String saupjang = (String) request.getSession().getAttribute("saupjang");
        String kname = (String) request.getSession().getAttribute("kname");

        model.addAttribute("confirmUsers",
                orderSignService.getConfirmUsersBySaupjang(saupjang));

        // 기본 확인자는 "이름" 기준
        model.addAttribute("defaultConfirmUser", kname);
        model.addAttribute("defaultConfirmUserName", kname);
    }

    private String commonPage(
            String signType,
            String title,
            String keyword,
            String mbsNo,
            HttpServletRequest request,
            Model model) {

        String userLevel = (String) request.getSession().getAttribute("userLevel");
        String saupjang = (String) request.getSession().getAttribute("saupjang");

        if (keyword != null && !keyword.trim().isEmpty()) {
            List<CustomerRowDto> customers = orderSignService
                    .searchCustomers(keyword.trim(), userLevel, saupjang);
            model.addAttribute("customers", customers);
            model.addAttribute("keyword", keyword);
        }

        if (mbsNo != null && !mbsNo.trim().isEmpty()) {
            List<ErpOrderRepository.OrderRowWithSign> orders = orderSignService
                    .getOrdersByCustomerWithSign(mbsNo, signType);
            model.addAttribute("orders", orders);
            model.addAttribute("mbsNo", mbsNo);
        }

        model.addAttribute("title", title);
        model.addAttribute("signType", signType);
        model.addAttribute("consentText",
                orderSignService.getConsentText(signType));

        return "sign/sign_main";
    }

    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveSign(
            @RequestBody SignSaveRequest req,
            HttpServletRequest request) {

        Map<String, Object> result = new HashMap<>();

        String signUser = request.getUserPrincipal() != null
                ? request.getUserPrincipal().getName()
                : (String) request.getSession().getAttribute("userId");

        String signIp = request.getRemoteAddr();

        // 확인자는 이름으로 저장/표시 (빈 값이면 로그인 사용자 이름 fallback)
        String confirmUserName = req.getConfirmUser();
        if (confirmUserName == null || confirmUserName.trim().isEmpty()) {
            confirmUserName = (String) request.getSession().getAttribute("kname");
        }

        orderSignService.saveSign(
                req.getSignType(),
                req.getMbsNo(),
                req.getOderNo(),
                req.getConsentText(),
                req.getSignatureDataUrl(),
                signUser,
                signIp,
                confirmUserName,
                req.getReceiptType()
        );

        orderSignService.generateSignPdf(req.getSignType(), req.getOderNo(), signUser, req.getReceiptType());

        result.put("success", true);
        result.put("message", "사인이 저장 되었습니다.");
        result.put("downloadUrl",
                "/sign/pdf/download?signType=" + req.getSignType()
                        + "&oderNo=" + req.getOderNo()
                        + "&receiptType=" + req.getReceiptType()
        );

        return result;
    }

    // =========================
    // PDF 다운로드
    // =========================
    @GetMapping("/pdf/download")
    public ResponseEntity<byte[]> downloadPdf(
            @RequestParam String signType,
            @RequestParam String oderNo,
            @RequestParam(required = false) String receiptType
    ) {
        if (signType == null || signType.trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "signType is required");
        }
        if (oderNo == null || oderNo.trim().isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "oderNo is required");
        }

        // RECEIVE는 receiptType 필수
        if ("RECEIVE".equalsIgnoreCase(signType) && (receiptType == null || receiptType.trim().isEmpty())) {
            throw new ResponseStatusException(BAD_REQUEST, "receiptType is required for RECEIVE");
        }

        byte[] pdfBytes = orderSignService.loadSignPdf(signType, oderNo, receiptType);

        String safeSignType = signType.trim().toUpperCase();
        String rt = (receiptType == null ? "" : receiptType.trim().toUpperCase());
        String filename = rt.isEmpty()
                ? (oderNo.trim() + "_" + safeSignType + ".pdf")
                : (oderNo.trim() + "_" + safeSignType + "_" + rt + ".pdf");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

    @GetMapping("/discard/form")
    public String discardForm(
            @RequestParam String oderNo,
            HttpServletRequest request,
            Model model) {
        String kname = (String) request.getSession().getAttribute("kname");
        String saupjang = orderSignService.getSaupjangByOderNo(oderNo);

        OrderDetailDto order = orderSignService.getOrderDetailForSign(oderNo);

        List<ConfirmUserDto> confirmUsers = orderSignService.getConfirmUsersBySaupjang(saupjang);

        model.addAttribute("title", "제품 폐기 동의서");
        model.addAttribute("order", order);
        model.addAttribute("confirmUsers", confirmUsers);

        // 기본 확인자 이름
        model.addAttribute("defaultConfirmUser", kname);

        model.addAttribute("consentText",
                orderSignService.getConsentText("DISCARD"));
        model.addAttribute("today", java.time.LocalDate.now());
        model.addAttribute("signType", "DISCARD");

        return "sign/sign_discard_form";
    }

    @GetMapping("/receive/form")
    public String receiveForm(
            @RequestParam String oderNo,
            HttpServletRequest request,
            Model model) {
        String kname = (String) request.getSession().getAttribute("kname");
        String saupjang = orderSignService.getSaupjangByOderNo(oderNo);

        OrderDetailDto order = orderSignService.getOrderDetailForSign(oderNo);

        List<ConfirmUserDto> confirmUsers = orderSignService.getConfirmUsersBySaupjang(saupjang);

        model.addAttribute("title", "오더 인수 확인서");
        model.addAttribute("order", order);
        model.addAttribute("confirmUsers", confirmUsers);

        // 기본 확인자 이름
        model.addAttribute("defaultConfirmUser", kname);

        model.addAttribute("consentText",
                orderSignService.getConsentText("RECEIVE"));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("signType", "RECEIVE");

        return "sign/sign_receive_form";
    }

    @GetMapping("/list")
    public String signList(
            @RequestParam(required = false) String saupjang,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String oderNo,
            HttpServletRequest request,
            Model model) {
        // 1. 날짜 기본값 설정 (최근 7일)
        if (startDate == null || startDate.isEmpty())
            startDate = LocalDate.now().minusDays(7).toString();
        if (endDate == null || endDate.isEmpty())
            endDate = LocalDate.now().toString();

        Map<String, Object> params = new HashMap<>();
        String sessionRole = (String) request.getSession().getAttribute("role");
        String sessionSaup = (String) request.getSession().getAttribute("saupjang");

        // 2. 권한 필터링 및 사업장 파라미터 처리
        String targetSaup = saupjang;

        if (!"ROLE_ADMIN".equals(sessionRole)) {
            // 관리자가 아니면 무조건 본인 세션의 사업장으로 고정
            targetSaup = sessionSaup;
        }

        params.put("saupjang", targetSaup);
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        params.put("keyword", keyword);
        params.put("oderNo", oderNo);

        // MyBatis 실행
        List<OrderSignResultDto> list = orderSignMapper.selectOrderSignList(params);

        // 3. 화면(Model)에 데이터 전달
        model.addAttribute("signList", list);
        model.addAttribute("saupjang", targetSaup);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("keyword", keyword);
        model.addAttribute("oderNo", oderNo);

        return "sign/sign_list";
    }
}