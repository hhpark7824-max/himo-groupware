package com.board.board.service;

import com.board.board.dto.ConfirmUserDto;
import com.board.board.dto.OrderDetailDto;
import com.board.board.entity.ErpWreq1am;
import com.board.board.entity.ErpWreq1amId;
import com.board.board.entity.OrderSign;
import com.board.board.mapper.ErpCustomerMapper;
import com.board.board.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Date;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.properties.VerticalAlignment;

import com.board.board.dto.CustomerRowDto;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderSignService {

    private final ErpCustomerRepository customerRepository;
    private final ErpOrderRepository orderRepository;
    private final OrderSignRepository orderSignRepository;
    private final ErpWreq1amRepository erpWreq1amRepository;
    private final FtpService ftpService;

    private final ErpWpdt1amRepository erpWpdt1amRepository;
    private final ErpWpdt1bmRepository erpWpdt1bmRepository;

    private static final DateTimeFormatter REQ_DT_FMT = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");

    // =========================
    // PDF 디자인 상수
    // =========================
    private static final DeviceRgb BRAND = new DeviceRgb(33, 73, 120);
    private static final DeviceRgb LIGHT_BG = new DeviceRgb(245, 247, 250);
    private static final DeviceRgb BORDER_GRAY = new DeviceRgb(210, 214, 220);
    private static final DeviceRgb TEXT_SUB = new DeviceRgb(90, 90, 90);
    private static final DeviceRgb TEXT_MAIN = new DeviceRgb(35, 35, 35);

    private final ErpCustomerMapper erpCustomerMapper;

    public List<CustomerRowDto> searchCustomers(
            String keyword, String userLevel, String saupjang) {

        if (!StringUtils.hasText(keyword)) {
            return java.util.List.of();
        }

        String kw = keyword.trim();

        if ("9".equals(userLevel)) {
            return erpCustomerMapper.searchAllCustomers(kw);
        }

        if (!StringUtils.hasText(saupjang)) {
            return java.util.List.of();
        }

        return erpCustomerMapper.searchCustomersBySaupjang(saupjang.trim(), kw);
    }

    // 인수(RECEIVE) 전용: 화면과 동일하게 PDF에도 넣을 “고객 확인 사항”
    private static final java.util.List<String> DEFAULT_NOTICE_LINES = java.util.List.of(
            "피팅한 제품은 고객이 인수해 감을 원칙으로 합니다.\n피팅한 제품에 대하여 고객이 인수해 가지 않고 폐사 지점에서 보관을 인수하게 될 경우 그 보관 기간은 1년입니다.\n단, 상호 협의 하에 최대 1년까지 연장이 가능하나, 그 이후 특별한 사유 없이 고객이 미인수시는 하이모 규정에 의거 폐기합니다.",
            "품질 보증 기간은 고객의 제품 인수일로부터 6개월로 합니다.\n단, 아래 각 항의 경우에는 하이모가 품질 보증에 대하여 책임지지 않습니다.\n① 고객의 부주의(하이모 지점에서 관리 요령을 안내받고 그에 따라 관리해야 하는데, 그렇지 않은 경우 포함)로 인한 제품 손상\n② 하이모가 아닌 고객 또는 제 3자에 의한 임의 개조, 수선, 관리 등에 따른 제품의 손상이나 변형",
            "기타 사항은 관련 법률 및 소비자 분쟁 해결 기준에 의합니다."
    );

    // 인수(RECEIVE) 전용 증명 문구
    private static final String PROOF_TEXT =
            "제품의 인도 인수 사실을 증명하기 위하여 이 확인서 2부를 작성, 서명 또는 날인한 후 각 1부씩 보관합니다.";

    private static final String ORDER_PDF_DIR = "/opt/tomcat_board/order_pdf/";
    private static final String FONT_PATH = "/usr/share/fonts/nhn-nanum/NanumGothic.ttf";

    public String getConsentText(String signType) {
        return "DISCARD".equalsIgnoreCase(signType)
                ? "본인은 상기 제품의 폐기 처리에 관한 권한을 하이모에 일임하며, 이에 동의합니다."
                : "위 표기된 목적물의 제품을 인수함으로써 제품 일체의 권리를 인수자가 이전 받았음을 확인합니다.";
    }



    public java.util.List<ErpOrderRepository.OrderRowWithSign> getOrdersByCustomerWithSign(String mbsNo, String signType) {
        if (!StringUtils.hasText(mbsNo)) return java.util.List.of();
        return orderRepository.findOrdersByCustomerWithSign(mbsNo, signType);
    }

    public java.util.List<ConfirmUserDto> getConfirmUsersBySaupjang(String saupjang) {
        if (!StringUtils.hasText(saupjang)) return java.util.List.of();

        return orderRepository.findConfirmUsersBySaupjang(saupjang)
                .stream()
                .map(r -> {
                    ConfirmUserDto dto = new ConfirmUserDto();
                    dto.setUserId(r.getUserId());
                    dto.setUserName(r.getUserName());
                    return dto;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public void saveSign(
            String signType,
            String mbsNo,
            String oderNo,
            String consentText,
            String signatureDataUrl,
            String signUser,
            String signIp,
            String confirmUser,
            String receiptType
    ) {
        String st = (signType == null ? "" : signType.trim().toUpperCase());

        if (!StringUtils.hasText(oderNo)) throw new IllegalStateException("ODER_NO가 전달되지 않았습니다.");
        if (!StringUtils.hasText(signatureDataUrl)) throw new IllegalArgumentException("서명 데이터가 없습니다.");
        if (!StringUtils.hasText(confirmUser)) throw new IllegalStateException("확인자가 선택되지 않았습니다.");

        boolean isReceive = "RECEIVE".equals(st);
        boolean isDiscard = "DISCARD".equals(st);

        if (!isReceive && !isDiscard) {
            throw new IllegalArgumentException("알 수 없는 SIGN_TYPE: " + signType);
        }

        // receiptType 규칙
        // - RECEIVE: 필수
        // - DISCARD: 없음(무시/NULL 저장)
        String rt = null;
        if (isReceive) {
            if (!StringUtils.hasText(receiptType)) {
                throw new IllegalStateException("인수증 종류(receiptType)가 선택되지 않았습니다.");
            }
            rt = receiptType.trim().toUpperCase();
        }

        // 중복 방지 규칙
        if (isDiscard) {
            if (orderSignRepository.existsBySignTypeAndOderNo(st, oderNo)) {
                throw new IllegalStateException("이미 서명된 오더입니다.");
            }
        } else {
            if (orderSignRepository.existsBySignTypeAndOderNoAndReceiptType(st, oderNo, rt)) {
                throw new IllegalStateException("이미 서명된 오더입니다.");
            }
        }

        final byte[] signPngBytes = decodeDataUrlToBytes(signatureDataUrl);
        File tempFile = createTempJpg(signatureDataUrl, oderNo);

        try {
            String yyyyMm = new java.text.SimpleDateFormat("yyyy-MM").format(new Date());
            String remoteDir = resolveRemoteDir(st, yyyyMm);
            String fileName = oderNo + "_sign.jpg";
            ftpService.upload(tempFile, remoteDir, fileName);

            OrderSign sign = new OrderSign();
            sign.setSignType(st);
            sign.setMbsNo(mbsNo);
            sign.setOderNo(oderNo);
            sign.setReceiptType(rt); // DISCARD는 null
            sign.setSignText(consentText);
            sign.setSignFilePath(remoteDir + "/" + fileName);
            sign.setSignDt(LocalDateTime.now());
            sign.setSignUser(signUser);
            sign.setSignIp(signIp);
            sign.setConfirmUser(confirmUser); 

            orderSignRepository.save(sign);

            String saupjang = orderRepository.findSaupjangByOderNo(oderNo);
            if (!StringUtils.hasText(saupjang)) {
                throw new IllegalStateException("SAUPJANG을 찾을 수 없습니다. ODER_NO=" + oderNo);
            }

            String today = LocalDate.now().format(REQ_DT_FMT);
            String nowDt = LocalDateTime.now().format(DT_FMT);

            erpWreq1amRepository.deleteByOderNo(oderNo);

            String serNo = erpWreq1amRepository.findNextSerNo(saupjang, today);
            String signGrpSeq = erpWreq1amRepository.findNextSignGrpSeq(saupjang, today.substring(0, 6));
            String signGrp = saupjang + today.substring(2, 6) + signGrpSeq;

            ErpWreq1amId id = new ErpWreq1amId();
            id.setSaupjang(saupjang);
            id.setReqDt(today);
            id.setSerNo(serNo);

            ErpWreq1am req = new ErpWreq1am();
            req.setId(id);
            req.setReqCndtn(signUser);
            req.setOderNo(oderNo);
            req.setCnfmYn("N");
            req.setSignYn("Y");
            req.setSignGrp(signGrp);
            req.setReqDiv("1");
            req.setRgstDt(nowDt);
            req.setRgstUsrId(signUser);

            erpWreq1amRepository.save(req);

            if (isReceive) {
                applyReceiveBusinessTables(saupjang, today, signUser, confirmUser, signGrp, mbsNo, oderNo);
            }

            // PDF 생성
            generateSignPdfInternal(st, oderNo, consentText, confirmUser, rt, signPngBytes);

        } finally {
            if (tempFile.exists()) tempFile.delete();
        }
    }

    @Transactional(readOnly = true)
    public void generateSignPdf(String signType, String oderNo, String printUser, String receiptType) {
        Path p = resolvePdfPath(signType, oderNo, receiptType);
        if (Files.exists(p)) return;
        throw new IllegalStateException("PDF 파일이 존재하지 않습니다. path=" + p);
    }

    @Transactional(readOnly = true)
    public byte[] loadSignPdf(String signType, String oderNo, String receiptType) {
        try {
            Path p = resolvePdfPath(signType, oderNo, receiptType);
            return Files.readAllBytes(p);
        } catch (Exception e) {
            throw new RuntimeException("PDF 파일 읽기 실패", e);
        }
    }

    // 파일 경로 정책:
    // - DISCARD: /DISCARD/oderNo_DISCARD.pdf
    // - RECEIVE: /RECEIVE/oderNo_RECEIVE_receiptType.pdf
    private Path resolvePdfPath(String signType, String oderNo, String receiptType) {
        String st = (signType == null ? "" : signType.trim().toUpperCase());
        if (st.isEmpty()) st = "UNKNOWN";

        if ("DISCARD".equals(st)) {
            return Path.of(ORDER_PDF_DIR + st + "/" + oderNo + "_" + st + ".pdf");
        }

        String rt = (receiptType == null ? "" : receiptType.trim().toUpperCase());
        if (rt.isEmpty()) rt = "UNKNOWN";

        return Path.of(ORDER_PDF_DIR + st + "/" + oderNo + "_" + st + "_" + rt + ".pdf");
    }

    private void generateSignPdfInternal(
            String signType,
            String oderNo,
            String consentText,
            String confirmUser,
            String receiptType,
            byte[] signPngBytes
    ) {
        String st = (signType == null ? "" : signType.trim().toUpperCase());

        if ("DISCARD".equals(st)) {
            generateDiscardPdfSameAsForm(oderNo, consentText, confirmUser, signPngBytes);
            return;
        }
        if ("RECEIVE".equals(st)) {
            generateReceivePdf(oderNo, consentText, confirmUser, receiptType, signPngBytes);
            return;
        }
        throw new IllegalArgumentException("알 수 없는 SIGN_TYPE: " + signType);
    }

    // =========================
    // DISCARD PDF (디자인 개선)
    // - RECEIVE 스타일과 통일감 있게 정리
    // - 기능/로직 변경 없음
    // =========================
    private void generateDiscardPdfSameAsForm(
            String oderNo,
            String consentText,
            String confirmUser,
            byte[] signPngBytes
    ) {
        try {
            OrderDetailDto order = getOrderDetailForSign(oderNo);

            Path outFile = resolvePdfPath("DISCARD", oderNo, null);
            Files.createDirectories(outFile.getParent());

            PdfWriter writer = new PdfWriter(new FileOutputStream(outFile.toFile()));
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document doc = new Document(pdfDocument);
            doc.setFont(PdfFontFactory.createFont(FONT_PATH, PdfEncodings.IDENTITY_H));
            doc.setMargins(28, 28, 28, 28);

            // 헤더 (RECEIVE와 동일 톤)
            addDocHeader(doc, "제품 폐기 동의서", "DISCARD");

            // =========================
            // 인적사항
            // =========================
            doc.add(sectionTitle("○ 인적사항"));

            Table pTable = tableBox(new float[]{1.2f, 2.8f, 1.2f, 2.8f, 1.2f, 2.8f});
            pTable.addCell(labelCell("성명"));
            pTable.addCell(valueCell(nvl(order.getMbsName())));
            pTable.addCell(labelCell("전화번호"));
            pTable.addCell(valueCell(nvl(order.getHpNo())));
            pTable.addCell(labelCell("확인자"));
            pTable.addCell(valueCell(nvl(confirmUser))); // 확인자 이름 표시

            doc.add(pTable);

            // =========================
            // 제품내역
            // =========================
            doc.add(sectionTitle("○ 제품내역"));

            Table oTable = tableBox(new float[]{0.8f, 1.5f, 2.5f, 2.2f, 1.5f});
            oTable.addHeaderCell(headerCell("NO"));
            oTable.addHeaderCell(headerCell("오더일"));
            oTable.addHeaderCell(headerCell("오더번호"));
            oTable.addHeaderCell(headerCell("모델"));
            oTable.addHeaderCell(headerCell("비고"));

            oTable.addCell(valueCell("1").setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getOderDt())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getOderNo())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getModel())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(""));

            doc.add(oTable);

            // =========================
            // 동의 문구
            // =========================
            addConsentBox(doc, nvl(consentText));

            // =========================
            // 서명 영역
            // =========================
            addSignatureSection(doc, nvl(order.getMbsName()), signPngBytes);

            doc.close();
        } catch (Exception e) {
            throw new RuntimeException("DISCARD PDF 생성 실패", e);
        }
    }

    // =========================
    // RECEIVE PDF
    // =========================
    private void generateReceivePdf(
            String oderNo,
            String consentText,
            String confirmUser,
            String receiptType,
            byte[] signPngBytes
    ) {
        try {
            OrderDetailDto order = getOrderDetailForSign(oderNo);

            Path outFile = resolvePdfPath("RECEIVE", oderNo, receiptType);
            Files.createDirectories(outFile.getParent());

            PdfWriter writer = new PdfWriter(new FileOutputStream(outFile.toFile()));
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document doc = new Document(pdfDocument);
            doc.setFont(PdfFontFactory.createFont(FONT_PATH, PdfEncodings.IDENTITY_H));
            doc.setMargins(28, 28, 28, 28);

            addDocHeader(doc, "오더 인수 확인서", "RECEIVE");

            // 인적사항
            doc.add(sectionTitle("○ 인적사항"));

            Table pTable = tableBox(new float[]{1.2f, 2.8f, 1.2f, 2.8f, 1.2f, 2.8f});
            pTable.addCell(labelCell("성명"));
            pTable.addCell(valueCell(nvl(order.getMbsName())));
            pTable.addCell(labelCell("전화번호"));
            pTable.addCell(valueCell(nvl(order.getHpNo())));
            pTable.addCell(labelCell("확인자"));
            pTable.addCell(valueCell(nvl(confirmUser))); // ✅ 확인자 이름

            // 인수증종류 추가
            pTable.addCell(labelCell("인수증종류"));
            pTable.addCell(valueCell(toReceiptTypeLabel(receiptType)));
            pTable.addCell(new Cell(1, 4)
                    .add(new Paragraph(""))
                    .setBorder(new SolidBorder(BORDER_GRAY, 0.6f))
                    .setPaddingTop(6)
                    .setPaddingBottom(6));

            doc.add(pTable);

            // 제품내역
            doc.add(sectionTitle("○ 제품내역"));

            Table oTable = tableBox(new float[]{0.8f, 1.5f, 2.5f, 2.2f, 1.5f});
            oTable.addHeaderCell(headerCell("NO"));
            oTable.addHeaderCell(headerCell("오더일"));
            oTable.addHeaderCell(headerCell("오더번호"));
            oTable.addHeaderCell(headerCell("모델"));
            oTable.addHeaderCell(headerCell("비고"));

            oTable.addCell(valueCell("1").setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getOderDt())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getOderNo())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(nvl(order.getModel())).setTextAlignment(TextAlignment.CENTER));
            oTable.addCell(valueCell(""));
            doc.add(oTable);

            addConsentBox(doc, nvl(consentText));

            // 고객 확인 사항
            doc.add(sectionTitle("※ 고객 확인 사항"));

            Table noticeBox = new Table(1)
                    .setWidth(UnitValue.createPercentValue(100))
                    .setMarginBottom(10);

            Cell noticeCell = new Cell()
                    .setPadding(10)
                    .setBorder(new SolidBorder(BORDER_GRAY, 0.8f))
                    .setBackgroundColor(new DeviceRgb(252, 252, 252));

            for (int i = 0; i < DEFAULT_NOTICE_LINES.size(); i++) {
                noticeCell.add(new Paragraph((i + 1) + ". " + DEFAULT_NOTICE_LINES.get(i))
                        .setFontSize(8.8f)
                        .setFontColor(TEXT_SUB)
                        .setMultipliedLeading(1.35f)
                        .setMarginBottom(5));
            }

            noticeCell.add(new Paragraph(PROOF_TEXT)
                    .setFontSize(8.8f)
                    .setFontColor(TEXT_SUB)
                    .setMultipliedLeading(1.35f)
                    .setMarginTop(4)
                    .setMarginBottom(0));

            noticeBox.addCell(noticeCell);
            doc.add(noticeBox);

            addSignatureSection(doc, nvl(order.getMbsName()), signPngBytes);

            doc.close();
        } catch (Exception e) {
            throw new RuntimeException("RECEIVE PDF 생성 실패", e);
        }
    }

    private void addDocHeader(Document doc, String title, String typeCode) {
        Table top = new Table(new float[]{3f, 1.2f})
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(8);

        Cell left = new Cell()
                .add(new Paragraph("HIMO ORDER SIGN DOCUMENT")
                        .setFontSize(8)
                        .setFontColor(TEXT_SUB))
                .setBorder(Border.NO_BORDER)
                .setPadding(0);

        Cell right = new Cell()
                .add(new Paragraph(typeCode)
                        .setFontSize(8)
                        .setBold()
                        .setFontColor(BRAND)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER)
                .setPadding(0);

        top.addCell(left);
        top.addCell(right);

        doc.add(top);

        doc.add(new Paragraph(title)
                .setFontSize(16)
                .setBold()
                .setFontColor(TEXT_MAIN)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(4)
                .setMarginBottom(14));

        Table line = new Table(1).setWidth(UnitValue.createPercentValue(100)).setMarginBottom(10);
        line.addCell(new Cell()
                .setHeight(1.2f)
                .setBackgroundColor(BRAND)
                .setBorder(Border.NO_BORDER)
                .setPadding(0));
        doc.add(line);
    }

    private Paragraph sectionTitle(String text) {
        return new Paragraph(text)
                .setFontSize(10)
                .setBold()
                .setFontColor(BRAND)
                .setMarginTop(4)
                .setMarginBottom(6);
    }

    private Table tableBox(float[] cols) {
        return new Table(cols)
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(12)
                .setBorder(new SolidBorder(BORDER_GRAY, 0.8f));
    }

    private Cell headerCell(String t) {
        return new Cell()
                .add(new Paragraph(t)
                        .setFontSize(8.5f)
                        .setBold()
                        .setFontColor(new DeviceRgb(60, 60, 60)))
                .setBackgroundColor(new DeviceRgb(238, 242, 247))
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setPaddingTop(6)
                .setPaddingBottom(6)
                .setBorder(new SolidBorder(BORDER_GRAY, 0.6f));
    }

    private Cell labelCell(String t) {
        return new Cell()
                .add(new Paragraph(t)
                        .setFontSize(8.5f)
                        .setBold()
                        .setFontColor(new DeviceRgb(70, 70, 70)))
                .setBackgroundColor(LIGHT_BG)
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setPaddingTop(6)
                .setPaddingBottom(6)
                .setBorder(new SolidBorder(BORDER_GRAY, 0.6f));
    }

    private Cell valueCell(String t) {
        return new Cell()
                .add(new Paragraph(nvl(t))
                        .setFontSize(8.5f)
                        .setFontColor(TEXT_MAIN))
                .setPaddingTop(6)
                .setPaddingBottom(6)
                .setPaddingLeft(8)
                .setPaddingRight(6)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setBorder(new SolidBorder(BORDER_GRAY, 0.6f));
    }

    private void addConsentBox(Document doc, String text) {
        Table box = new Table(1)
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginTop(2)
                .setMarginBottom(12);

        Cell cell = new Cell()
                .add(new Paragraph(nvl(text))
                        .setFontSize(10)
                        .setFontColor(TEXT_MAIN)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMultipliedLeading(1.35f))
                .setPadding(10)
                .setBackgroundColor(new DeviceRgb(252, 252, 252))
                .setBorder(new SolidBorder(BORDER_GRAY, 0.8f));

        box.addCell(cell);
        doc.add(box);
    }

    private void addSignatureSection(Document doc, String customerName, byte[] signPngBytes) {
        String todayKor = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일"));

        doc.add(new Paragraph(todayKor)
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontSize(9.5f)
                .setFontColor(TEXT_SUB)
                .setMarginTop(8)
                .setMarginBottom(6));

        Table signTable = new Table(new float[]{1.2f, 2.8f})
                .setWidth(UnitValue.createPercentValue(52))
                .setHorizontalAlignment(HorizontalAlignment.RIGHT)
                .setMarginTop(2);

        signTable.addCell(labelCell("고객명"));
        signTable.addCell(valueCell(nvl(customerName)));

        signTable.addCell(labelCell("서명"));

        Cell signCell = new Cell()
                .setHeight(58)
                .setPadding(4)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setBorder(new SolidBorder(BORDER_GRAY, 0.6f));

        if (signPngBytes != null && signPngBytes.length > 0) {
            Image signImg = new Image(ImageDataFactory.create(signPngBytes))
                    .setAutoScale(true)
                    .setMaxHeight(46)
                    .setHorizontalAlignment(HorizontalAlignment.RIGHT);
            signCell.add(signImg);
        } else {
            signCell.add(new Paragraph("(인)")
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontColor(TEXT_SUB));
        }

        signTable.addCell(signCell);
        doc.add(signTable);
    }

    //  인수증종류 표시명 변환
    private String toReceiptTypeLabel(String receiptType) {
        if (!StringUtils.hasText(receiptType)) return "";

        String rt = receiptType.trim().toUpperCase();
        switch (rt) {
            case "PRE_FITTING":
                return "피팅전인수증";
            case "NO_FITTING":
                return "미피팅인수증";
            case "STORAGE":
                return "보관제품인수증";
            case "FITTING":
                return "피팅인수증";
            default:
                return rt;
        }
    }

    private String nvl(String s) {
        return (s == null) ? "" : s;
    }

    private byte[] decodeDataUrlToBytes(String dataUrl) {
        try {
            String base64 = dataUrl.substring(dataUrl.indexOf(",") + 1);
            return Base64.getDecoder().decode(base64);
        } catch (Exception e) {
            throw new IllegalArgumentException("서명 데이터URL 파싱 실패", e);
        }
    }

    private String resolveRemoteDir(String signType, String yyyyMm) {
        if ("RECEIVE".equalsIgnoreCase(signType)) return "/Delivery_order/Sign/" + yyyyMm;
        if ("DISCARD".equalsIgnoreCase(signType)) return "/Disuse_order/Sign/" + yyyyMm;
        throw new IllegalArgumentException("알 수 없는 SIGN_TYPE: " + signType);
    }

    private void applyReceiveBusinessTables(
            String saupjang,
            String today,
            String signUser,
            String confirmUser,
            String signGrp,
            String mbsNo,
            String oderNo
    ) {
        erpWpdt1bmRepository.insertReceiveHistory(
                oderNo,
                today,
                saupjang,
                mbsNo,
                "오더 인수 싸인 처리",
                signUser,
                signGrp,
                confirmUser
        );
    }

    private File createTempJpg(String dataUrl, String oderNo) {
        try {
            String base64 = dataUrl.substring(dataUrl.indexOf(",") + 1);
            byte[] imageBytes = Base64.getDecoder().decode(base64);

            BufferedImage srcImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (srcImage == null) throw new IllegalStateException("이미지 디코딩 실패");

            BufferedImage rgbImage = new BufferedImage(
                    srcImage.getWidth(),
                    srcImage.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g = rgbImage.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, rgbImage.getWidth(), rgbImage.getHeight());
            g.drawImage(srcImage, 0, 0, null);
            g.dispose();

            File tempDir = new File(System.getProperty("java.io.tmpdir"));
            if (!tempDir.exists()) tempDir.mkdirs();

            File outFile = new File(tempDir, oderNo + "_sign.jpg");
            ImageIO.write(rgbImage, "jpg", outFile);

            return outFile;

        } catch (Exception e) {
            throw new RuntimeException("서명 JPG 변환 실패", e);
        }
    }

    public OrderDetailDto getOrderDetailForSign(String oderNo) {
        return orderRepository.findOrderDetailForSign(oderNo)
                .orElseThrow(() -> new IllegalStateException("오더 정보를 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public String getSaupjangByOderNo(String oderNo) {
        String s = orderRepository.findSaupjangByOderNo(oderNo);
        if (!StringUtils.hasText(s)) {
            throw new IllegalStateException("SAUPJANG을 찾을 수 없습니다. ODER_NO=" + oderNo);
        }
        return s.trim();
    }
}