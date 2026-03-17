package com.contract.service;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.contract.dto.ContractDetailDto;
import com.contract.dto.ContractHeaderDto;
import com.contract.dto.ContractPrintRequest;
import com.contract.entity.Erpwmgt1ac;
import com.contract.entity.Erpwmgt5ca;
import com.contract.entity.Erpwmgt5cm;
import com.contract.entity.Erpwmgt8pr;
import com.contract.repository.Erpwcod7adRepository;
import com.contract.repository.Erpwmgt1acRepository;
import com.contract.repository.Erpwmgt5caRepository;
import com.contract.repository.Erpwmgt5cmRepository;
import com.contract.repository.Erpwmgt8prRepository;
import com.contract.repository.HxCodeRepository;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFontFactory;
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
import com.itextpdf.layout.properties.VerticalAlignment;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final Erpwmgt5caRepository caRepo;
    private final Erpwmgt5cmRepository cmRepo;
    private final Erpwmgt8prRepository prRepo;
    private final Erpwmgt1acRepository acRepo;
    private final HxCodeRepository hxCodeRepo;
    private final Erpwcod7adRepository cod7adRepo;

    private static final String PDF_DIR = "/opt/tomcat_board/contract_pdf/";
    private static final String FONT_PATH = "/usr/share/fonts/nhn-nanum/NanumGothic.ttf";

    @Transactional(readOnly = true)
    public byte[] loadPdfFile(String poderNo) {
        try {
            Path filePath = Path.of(PDF_DIR + poderNo + ".pdf");
            return Files.readAllBytes(filePath);
        } catch (Exception e) {
            throw new RuntimeException("PDF 파일 읽기 실패", e);
        }
    }

    @Transactional(readOnly = true)
    public ContractHeaderDto loadHeader(String poderNo) {
        Erpwmgt5ca ca = caRepo.findById(poderNo)
                .orElseThrow(() -> new RuntimeException("견적서 없음"));

        Erpwmgt1ac ac = (ca.getMbsNo() == null || ca.getMbsNo().isBlank())
                ? null
                : acRepo.findById(ca.getMbsNo()).orElse(null);

        String gender = !nvl(ac != null ? ac.getGender() : null).isBlank()
                ? nvl(ac.getGender())
                : nvl(ca.getGender());

        // ERPWMGT1AC 컬럼명: BRTH_DT
        String birthDt = !nvl(ac != null ? ac.getBrthDt() : null).isBlank()
                ? nvl(ac.getBrthDt())
                : nvl(ca.getBrthDt());

        // 고객 동의 INFO_SMS 우선, 없으면 헤더 SMS_YN
        String smsYn = !nvl(ac != null ? ac.getInfoSms() : null).isBlank()
                ? nvl(ac.getInfoSms())
                : nvl(ca.getSmsYn());

        String phoneNo = !nvl(ca.getPhoneNo()).isBlank()
                ? nvl(ca.getPhoneNo())
                : (ac != null ? nvl(ac.getHpNo()) : "");

        return ContractHeaderDto.builder()
                .poderNo(ca.getPoderNo())
                .poderDt(ca.getPoderDt())
                .confirmYn(nvl(ca.getConfirmYn()))
                .confirmDt(nvl(ca.getConfirmDt()))
                .saupjang(ca.getSaupjang())
                .phoneNo(phoneNo)
                .mbsNo(ca.getMbsNo())
                .mbsName(ca.getMbsName())
                .gender(gender)
                .birthDt(birthDt)
                .smsYn(smsYn)
                .psaleAmt(ca.getPsaleAmt())

                // 아래 필드들은 DTO에 있어야 함 (이미 추가하신 버전 기준)
                .customerAddr(ac != null ? nvl(ac.getHAddr()) : "")
                .deliveryDueDt(nvl(ca.getExpGvnDt()))
                .freeAsCnt(toIntString(ca.getAsAddCnt()))
                .poderPcs(toIntString(ca.getPoderPcs()))
                .confirmUserId(nvl(ca.getUEmpno()))
                .remark("")
                .build();
    }

    @Transactional(readOnly = true)
    public List<ContractDetailDto> loadDetails(String poderNo, String poderDt) {
        List<Erpwmgt5cm> rows = cmRepo.findByPoderNoOrderByPoderSeq(poderNo);
        List<ContractDetailDto> result = new ArrayList<>();

        for (Erpwmgt5cm d : rows) {
            String baseDcCode = nvl(d.getBaseDcCode());
            String baseDcName = !baseDcCode.isBlank()
                    ? nvl(hxCodeRepo.findNameByTypeAndCode("1127", baseDcCode))
                    : "";

            String dcGubunCode = nvl(d.getDcGubun());
            String dcGubunName = !dcGubunCode.isBlank()
                    ? nvl(hxCodeRepo.findNameByTypeAndCode("1110", dcGubunCode))
                    : "";

            String dcGubun1Code = nvl(d.getDcGubun1());
            String dcGubun1Name = !dcGubun1Code.isBlank()
                    ? nvl(hxCodeRepo.findNameByTypeAndCode("1113", dcGubun1Code))
                    : "";

            String dcGubun2Code = nvl(d.getDcGubun2());
            String dcGubun2Name = !dcGubun2Code.isBlank()
                    ? nvl(hxCodeRepo.findNameByTypeAndCode("1117", dcGubun2Code))
                    : "";

            String sizeType = (poderDt != null && poderDt.compareTo("20221231") <= 0) ? "SIZEAMT_OLD" : "SIZEAMT";
            String capGrade = nvl(d.getSizeCode());

            long sizeAmt = 0L;
            String sizeName = capGrade;
            if (!capGrade.isBlank()) {
                Long rawSize = cod7adRepo.findConstByGubun(sizeType, capGrade);
                sizeAmt = rawSize != null ? rawSize : 0L;

                String rmk = cod7adRepo.findRmkByGubun(sizeType, capGrade);
                if (!nvl(rmk).isBlank()) sizeName = rmk;
            }

            String densityCode = nvl(d.getDensityCode());
            String densityName = densityCode;
            if (!densityCode.isBlank()) {
                String nm = hxCodeRepo.findNameByTypeAndCode("7210", densityCode);
                if (!nvl(nm).isBlank()) densityName = nm;
            }

            long densityAmt = 0L;
            if (!densityCode.isBlank()) {
                BigDecimal rawDensity = hxCodeRepo.findConstByCode("7218", densityCode);
                densityAmt = rawDensity != null ? rawDensity.longValue() : 0L;
            }

            String lengthCode = nvl(d.getLengthCode());
            String bobYn = nvl(d.getBobYn());
            String halfVent = nvl(d.getHalfVent());

            long hlangAmt = 0L;
            if (!lengthCode.isBlank()) {
                Double rawHlang = cmRepo.calcHairLength(lengthCode, bobYn);
                hlangAmt = rawHlang != null ? rawHlang.longValue() : 0L;
            }

            long halfVentAmt = 0L;
            if ("Y".equalsIgnoreCase(halfVent) && !lengthCode.isBlank()) {
                BigDecimal rawHalf = hxCodeRepo.findConstByCode("7214", lengthCode);
                halfVentAmt = rawHalf != null ? rawHalf.longValue() : 0L;
                hlangAmt = 0L; // PB 로직
            }

            long lengthAmt = hlangAmt + halfVentAmt;

            String lengthName = lengthCode;
            if (!lengthCode.isBlank()) {
                String nm = hxCodeRepo.findNameByTypeAndCode("7213", lengthCode);
                if (!nvl(nm).isBlank()) lengthName = nm;
            }

            String partCode = nvl(d.getPartCode());
            String partName = partCode;
            if (!partCode.isBlank()) {
                String nm = hxCodeRepo.findNameByTypeAndCode("7216", partCode);
                if (!nvl(nm).isBlank()) partName = nm;
            }

            String moColorCode = nvl(d.getMoColor());
            String moColorName = moColorCode;
            if (!moColorCode.isBlank()) {
                String nm = hxCodeRepo.findNameByTypeAndCode("7217", moColorCode);
                if (!nvl(nm).isBlank()) moColorName = nm;
            }

            String partOptionCode = nvl(d.getPartOption());
            String partOptionName = partOptionCode;
            if (!partOptionCode.isBlank()) {
                String nm = hxCodeRepo.findNameByTypeAndCode("7216", partOptionCode);
                if (!nvl(nm).isBlank()) partOptionName = nm;
            }

            ContractDetailDto dto = ContractDetailDto.builder()
                    .poderSeq(d.getPoderSeq())
                    .pusModel(d.getPusModel())

                    .sizeCode(capGrade).sizeName(sizeName)
                    .densityCode(densityCode).densityName(densityName)
                    .lengthCode(lengthCode).lengthName(lengthName)

                    .baseDcCode(baseDcCode).baseDcName(baseDcName)
                    .dcGubunCode(dcGubunCode).dcGubunName(dcGubunName)
                    .dcGubun1Code(dcGubun1Code).dcGubun1Name(dcGubun1Name)
                    .dcGubun2Code(dcGubun2Code).dcGubun2Name(dcGubun2Name)

                    .partCode(partCode).partName(partName)
                    .moColorCode(moColorCode).moColorName(moColorName)
                    .partOptionCode(partOptionCode).partOptionName(partOptionName)

                    .couponNo(d.getCouponNo())
                    .couponNo2(d.getCouponNo2())

                    .capSize1(d.getCapSize1() != null ? d.getCapSize1().doubleValue() : null)
                    .capSize2(d.getCapSize2() != null ? d.getCapSize2().doubleValue() : null)
                    .circumSize(d.getCircumSize() != null ? d.getCircumSize().doubleValue() : null)

                    .baseAmt(nvlNum(d.getBaseAmt()))
                    .psaleAmt(nvlNum(d.getPsaleAmt()))
                    .sizeAmt(sizeAmt)
                    .densityAmt(densityAmt)
                    .lengthAmt(lengthAmt)

                    .partAmt(nvlNum(d.getPartAmt()))
                    .moColorAmt(nvlNum(d.getMoColorAmt()))
                    .partOptionAmt(nvlNum(d.getPartOptionAmt()))
                    .fitAmt(nvlNum(d.getFitAmt()))
                    .tcAmt(nvlNum(d.getTcAmt()))
                    .hlAmt(nvlNum(d.getHlAmt()))
                    .rcmoAmt(nvlNum(d.getRcmoAmt()))
                    .antiAmt(nvlNum(d.getAntiAmt()))
                    .fedAmt(nvlNum(d.getFedAmt()))

                    .baseDcAmt(nvlNum(d.getBaseDcAmt()))
                    .dcAmt(nvlNum(d.getDcAmt()))
                    .dcAmt1(nvlNum(d.getDcAmt1()))
                    .addDcAmt(nvlNum(d.getAddDcAmt()))
                    .userDcAmt(nvlNum(d.getUserDc()))
                    .dsDcAmt(nvlNum(d.getDsDcAmt()))
                    .dc10Amt(nvlNum(d.getDc10Amt()))
                    .couponAmt(nvlNum(d.getCouponAmt()))
                    .couponAmt2(nvlNum(d.getCouponAmt2()))
                    .promoAmt(nvlNum(d.getPromoAmt()))

                    .halfVent(d.getHalfVent())
                    .rcmoYn(d.getRcmoYn())
                    .bobYn(d.getBobYn())
                    .fitYn(d.getFitYn())
                    .tcYn(d.getTcYn())
                    .hlYn(d.getHlYn())
                    .fedYn(d.getFedYn())
                    .build();

            result.add(dto);
        }

        return result;
    }

    public void generatePdf(ContractPrintRequest req) {
        String poderNo = req.getPoderNo();

        try {
            ContractHeaderDto head = loadHeader(poderNo);
            List<ContractDetailDto> details = loadDetails(poderNo, head.getPoderDt());

            byte[] signBytes = decodeBase64Image(req.getSignImageBase64());

            Path outFile = Path.of(PDF_DIR + poderNo + ".pdf");
            Files.createDirectories(outFile.getParent());

            Document doc = new Document(new PdfDocument(new PdfWriter(new FileOutputStream(outFile.toFile()))));
            doc.setFont(PdfFontFactory.createFont(FONT_PATH, PdfEncodings.IDENTITY_H));
            doc.setMargins(16, 16, 16, 16);

            // 제목
            doc.add(new Paragraph("하이모 제품 구매계약서")
                    .setFontSize(15)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(6));

            // 1) 상단 고객/계약 정보 + 약관 요약
            addHeaderTable(doc, head);

            // 2) 이용약관 (스캔본 중간 큰 블록)
            addUsageTermsSection(doc);

            // 3) 계약내역 (구매수량, 무상AS, 인도예정일, 확인금액, 비고)
            addContractSummarySection(doc, head, details);

            // 4) 제품내역 (복수건 반복)
            for (ContractDetailDto d : details) {
                addDetailSection(doc, d);
            }

            // 5) 서명
            addSignSection(doc, head, signBytes);

            doc.close();

            savePrintLog(poderNo, outFile.toString());

        } catch (Exception e) {
            throw new RuntimeException("계약서 PDF 생성 실패", e);
        }
    }

    // -------------------- PDF 섹션 --------------------

    /**
     * 스캔본 상단 영역:
     * 고객성명 / 성별 / 생년월일 / 계약일자
     * 핸드폰번호 / 문자수신 / 문서번호 / 이용동의 / 확인자
     * + 약관 요약(1~5)
     */
    private void addHeaderTable(Document doc, ContractHeaderDto head) {
        Table hTable = new Table(new float[]{1.1f, 2.0f, 1.1f, 2.0f, 1.1f, 2.0f})
                .setWidth(UnitValue.createPercentValue(100));

        hTable.addCell(labelCell("고객성명"));
        hTable.addCell(valueCell(nvl(head.getMbsName())));

        hTable.addCell(labelCell("성별"));
        hTable.addCell(valueCell("1".equals(nvl(head.getGender())) ? "●남  ○여" : "○남  ●여"));

        hTable.addCell(labelCell("생년월일"));
        hTable.addCell(valueCell(formatDate(head.getBirthDt())));

        hTable.addCell(labelCell("계약일자"));
        hTable.addCell(valueCell(formatDate(getContractDate(head))));

        hTable.addCell(labelCell("핸드폰번호"));
        hTable.addCell(valueCell(nvl(head.getPhoneNo())));

        hTable.addCell(labelCell("문자수신"));
        hTable.addCell(valueCell(toYesNoEng(head.getSmsYn())));

        hTable.addCell(labelCell("문서번호"));
        hTable.addCell(valueCell(nvl(head.getPoderNo())));

        hTable.addCell(labelCell("이용동의"));
        hTable.addCell(valueCell("Y".equalsIgnoreCase(nvl(head.getConfirmYn())) ? "●동의  ○미동의" : "○동의  ●미동의"));

        hTable.addCell(labelCell("확인자"));
        hTable.addCell(valueCell(nvl(head.getConfirmUserId())));

        doc.add(hTable.setMarginBottom(3));

        // 약관 요약 라인 (스캔본 상단 1~5)
        Table summaryTerms = new Table(new float[]{1})
                .setWidth(UnitValue.createPercentValue(100));

        summaryTerms.addCell(new Cell()
                .add(new Paragraph(getTermsSummaryText())
                        .setFontSize(5.8f)
                        .setMultipliedLeading(0.95f))
                .setPadding(4));

        doc.add(summaryTerms.setMarginBottom(4));
    }

    /**
     * 스캔본의 "이용약관" 긴 본문 블록
     */
    private void addUsageTermsSection(Document doc) {
        doc.add(new Paragraph("이용약관")
                .setBold()
                .setFontSize(7.5f)
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(214, 236, 255))
                .setPaddingLeft(4)
                .setPaddingTop(2)
                .setPaddingBottom(2)
                .setMarginBottom(2));

        Table t = new Table(new float[]{1})
                .setWidth(UnitValue.createPercentValue(100));

        t.addCell(new Cell()
                .add(new Paragraph(getUsageTermsText())
                        .setFontSize(5.15f)
                        .setMultipliedLeading(0.90f))
                .setPadding(4));

        doc.add(t.setMarginBottom(4));
    }

    private void addContractSummarySection(Document doc, ContractHeaderDto head, List<ContractDetailDto> details) {
        doc.add(new Paragraph("계약내역")
                .setBold()
                .setFontSize(7.5f)
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(214, 236, 255))
                .setPaddingLeft(4)
                .setPaddingTop(2)
                .setPaddingBottom(2)
                .setMarginBottom(2));

        long totalPsaleAmt = 0L;
        for (ContractDetailDto d : details) {
            totalPsaleAmt += d.getPsaleAmt();
        }

        String buyQty = nvl(head.getPoderPcs());
        if (buyQty.isBlank()) buyQty = String.valueOf(details.size());

        String freeAsCnt = nvl(head.getFreeAsCnt());
        if (!freeAsCnt.isBlank()) freeAsCnt += " (회)";

        Table t = new Table(new float[]{1.2f, 1.7f, 1.2f, 1.7f, 1.3f, 2.0f, 1.7f, 2.2f})
                .setWidth(UnitValue.createPercentValue(100));

        t.addCell(labelCell("구매수량"));
        t.addCell(valueCell(buyQty + " (PCS)"));

        t.addCell(labelCell("무상 AS횟수"));
        t.addCell(valueCell(freeAsCnt));

        t.addCell(labelCell("인도예정일"));
        t.addCell(valueCell(formatDate(head.getDeliveryDueDt())));

        t.addCell(labelCell("확인 정착가(기준)"));
        t.addCell(moneyCell(totalPsaleAmt));

        t.addCell(labelCell("비고"));
        t.addCell(new Cell(1, 7)
                .add(new Paragraph(nvl(head.getRemark())).setFontSize(6.0f))
                .setMinHeight(18)
                .setPaddingLeft(3));

        doc.add(t.setMarginBottom(4));
    }

    private void addDetailSection(Document doc, ContractDetailDto d) {
        doc.add(new Paragraph("제품내역")
                .setBold()
                .setFontSize(7.5f)
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(214, 236, 255))
                .setPaddingLeft(4)
                .setPaddingTop(2)
                .setPaddingBottom(2)
                .setMarginBottom(2));

        Table mt = new Table(new float[]{1.1f, 2.1f, 1.0f, 1.8f, 1.0f, 1.4f, 1.2f, 2.3f})
                .setWidth(UnitValue.createPercentValue(100));

        long optionAmt = d.getPartAmt()
                + d.getDensityAmt()
                + d.getSizeAmt()
                + d.getAntiAmt()
                + d.getRcmoAmt()
                + d.getFitAmt()
                + d.getTcAmt()
                + d.getHlAmt()
                + d.getLengthAmt()
                + d.getMoColorAmt()
                + d.getPartOptionAmt()
                + d.getFedAmt();

        long discountAmt = d.getDcAmt()
                + d.getDcAmt1()
                + d.getAddDcAmt()
                + d.getBaseDcAmt()
                + d.getCouponAmt()
                + d.getDsDcAmt()
                + d.getCouponAmt2()
                + d.getPromoAmt();

        // 1행 요약
        mt.addCell(labelCell("제품금액"));
        mt.addCell(moneyCell(d.getBaseAmt()));

        mt.addCell(labelCell("옵션금액"));
        mt.addCell(new Cell(1, 3)
                .add(new Paragraph(fmtMoney(optionAmt)).setFontSize(6.3f))
                .setTextAlignment(TextAlignment.RIGHT)
                .setPaddingRight(3));

        mt.addCell(labelCell("할인금액"));
        mt.addCell(new Cell()
                .add(new Paragraph(fmtMoney(discountAmt)).setFontSize(6.3f))
                .setTextAlignment(TextAlignment.RIGHT)
                .setPaddingRight(3));

        // 상세 행들
        mt.addCell(labelCell("모델"));
        mt.addCell(valueCell(nvl(d.getPusModel())));
        mt.addCell(labelCell("모량"));
        mt.addCell(valueCell(nvl(d.getDensityName()) + " (" + fmtMoney(d.getDensityAmt()) + ")"));
        mt.addCell(labelCell("FIT"));
        mt.addCell(valueCell(toYesNoEng(d.getFitYn())));
        mt.addCell(labelCell("기본할인"));
        mt.addCell(moneyCell(d.getBaseDcAmt()));

        mt.addCell(labelCell("반접어"));
        mt.addCell(valueCell(toYesNoEng(d.getHalfVent())));
        mt.addCell(labelCell("모장"));
        mt.addCell(valueCell(nvl(d.getLengthName()) + " (" + fmtMoney(d.getLengthAmt()) + ")"));
        mt.addCell(labelCell("RC모"));
        mt.addCell(valueCell(toYesNoEng(d.getRcmoYn())));
        mt.addCell(labelCell("할인1"));
        mt.addCell(moneyCell(d.getDcAmt()));

        mt.addCell(labelCell("CAP SIZE"));
        mt.addCell(valueCell(formatCap(d.getCapSize1(), d.getCapSize2())));
        mt.addCell(labelCell("사이즈"));
        mt.addCell(valueCell(nvl(d.getSizeName()) + " (" + fmtMoney(d.getSizeAmt()) + ")"));
        mt.addCell(labelCell("Highlight"));
        mt.addCell(valueCell(toYesNoEng(d.getHlYn())));
        mt.addCell(labelCell("할인2"));
        mt.addCell(moneyCell(d.getDcAmt1()));

        mt.addCell(labelCell("머리둘레"));
        mt.addCell(valueCell(formatCircum(d.getCircumSize())));
        mt.addCell(labelCell("PART"));
        mt.addCell(valueCell(nvl(d.getPartName())));
        mt.addCell(labelCell("BOB"));
        mt.addCell(valueCell(toYesNoEng(d.getBobYn())));
        mt.addCell(labelCell("추가할인"));
        mt.addCell(moneyCell(d.getAddDcAmt()));

        mt.addCell(labelCell("고객소개"));
        mt.addCell(moneyCell(d.getUserDcAmt()));
        mt.addCell(labelCell("패더라인"));
        mt.addCell(valueCell(toYesNoEng(d.getFedYn())));
        mt.addCell(labelCell("투톤컬러"));
        mt.addCell(moneyCell(d.getTcAmt()));
        mt.addCell(labelCell("쿠폰번호"));
        mt.addCell(valueCell(nvl(d.getCouponNo())));

        mt.addCell(labelCell("모 컬러"));
        mt.addCell(valueCell(nvl(d.getMoColorName()) + " (" + fmtMoney(d.getMoColorAmt()) + ")"));
        mt.addCell(labelCell("파트옵션"));
        mt.addCell(valueCell(nvl(d.getPartOptionName()) + " (" + fmtMoney(d.getPartOptionAmt()) + ")"));
        mt.addCell(labelCell("쿠폰금액"));
        mt.addCell(moneyCell(d.getCouponAmt()));
        mt.addCell(labelCell("쿠폰번호2"));
        mt.addCell(valueCell(nvl(d.getCouponNo2())));

        mt.addCell(labelCell("최종금액"));
        mt.addCell(new Cell(1, 7)
                .add(new Paragraph(fmtMoney(d.getPsaleAmt())).setFontSize(7f).setBold())
                .setFontColor(ColorConstants.RED)
                .setTextAlignment(TextAlignment.RIGHT)
                .setPaddingRight(4));

        doc.add(mt.setMarginBottom(4));
    }

    private void addSignSection(Document doc, ContractHeaderDto head, byte[] signBytes) {
        doc.add(new Paragraph("유한책임회사 하이모    대표자 : ____________ (인)")
                .setFontSize(7.2f)
                .setBold()
                .setMarginTop(2));

        doc.add(new Paragraph("고객 성명 : " + nvl(head.getMbsName()) + "                          (인)")
                .setFontSize(7.2f)
                .setTextAlignment(TextAlignment.RIGHT));

        if (signBytes != null && signBytes.length > 0) {
            doc.add(new Image(ImageDataFactory.create(signBytes))
                    .setWidth(55)
                    .setHorizontalAlignment(HorizontalAlignment.RIGHT)
                    .setMarginTop(-16));
        }

        if (!nvl(head.getCustomerAddr()).isBlank()) {
            doc.add(new Paragraph("주   소 : " + nvl(head.getCustomerAddr()))
                    .setFontSize(6.5f)
                    .setMarginTop(0));
        }
    }

    // -------------------- 출력이력 --------------------

    private void savePrintLog(String pNo, String path) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        Long nextId = prRepo.nextPrintIdByMax();

        prRepo.save(
                Erpwmgt8pr.builder()
                        .printId(nextId)
                        .poderNo(pNo)
                        .printDt(now)
                        .printUsrId("SYSTEM")
                        .printType("CONTRACT")
                        .filePath(path)
                        .rgstDt(now)
                        .rgstUsrId("SYSTEM")
                        .build());
    }

    // -------------------- 유틸 --------------------

    private byte[] decodeBase64Image(String base64) {
        if (base64 == null || base64.isBlank()) return new byte[0];
        String payload = base64.contains(",") ? base64.split(",", 2)[1] : base64;
        return Base64.getDecoder().decode(payload);
    }

    private String getContractDate(ContractHeaderDto head) {
        return !nvl(head.getConfirmDt()).isBlank() ? nvl(head.getConfirmDt()) : nvl(head.getPoderDt());
    }

    private Cell labelCell(String t) {
        return new Cell()
                .add(new Paragraph(nvl(t)).setFontSize(6.1f))
                .setBackgroundColor(new com.itextpdf.kernel.colors.DeviceRgb(190, 226, 250))
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setPadding(2);
    }

    private Cell valueCell(String t) {
        return new Cell()
                .add(new Paragraph(nvl(t)).setFontSize(6.1f))
                .setPaddingLeft(3)
                .setPaddingTop(2)
                .setPaddingBottom(2);
    }

    private Cell moneyCell(long v) {
        return new Cell()
                .add(new Paragraph(fmtMoney(v)).setFontSize(6.1f))
                .setTextAlignment(TextAlignment.RIGHT)
                .setPaddingRight(3)
                .setPaddingTop(2)
                .setPaddingBottom(2);
    }

    private String formatDate(String d) {
        if (d == null) return "";
        String v = d.replace("-", "").trim();
        return (v.length() == 8)
                ? v.substring(0, 4) + " 년 " + v.substring(4, 6) + " 월 " + v.substring(6) + " 일"
                : d;
    }

    private long nvlNum(BigDecimal n) {
        return (n == null) ? 0L : n.longValue();
    }

    private String nvl(String s) {
        return (s == null) ? "" : s;
    }

    private String fmtMoney(long v) {
        return String.format("%,d", v);
    }

    private String formatCap(Double a, Double b) {
        if (a == null || b == null) return "-";
        return String.format("%.2f X %.2f", a, b);
    }

    private String formatCircum(Double v) {
        if (v == null) return "-";
        return String.format("%.1f", v);
    }

    private String toIntString(BigDecimal n) {
        if (n == null) return "";
        return String.valueOf(n.intValue());
    }

    private String toYesNoEng(String yn) {
        return "Y".equalsIgnoreCase(nvl(yn)) ? "Yes  ● / No  ○" : "Yes  ○ / No  ●";
    }

    /**
     * 스캔본 상단의 짧은 약관 요약문(1~5)
     */
    private String getTermsSummaryText() {
        return "1. 개인정보의 수집·이용 목적 : 하이모 상품 및 서비스 소개, 사은 및 판촉행사, 시장조사 및 상품개발 연구\n"
             + "2. 수집항목 : 개인정보(성명, 성별, 생년월일, 연락처, 주소 등)\n"
             + "3. 보유 및 이용기간 : 동의 철회 시까지\n"
             + "4. 제3자 제공 및 위탁 : 하이모가 위 목적 수행을 위해 위탁한 업체\n"
             + "5. 고객님은 동의를 거부할 권리가 있으나, 거부 시 계약 진행이 제한될 수 있습니다.";
    }

    /**
     * 스캔본의 '이용약관' 긴 본문 대체 텍스트
     * (실제 문구 확정본이 있으면 이 메서드 내용만 바꾸면 됨)
     */
    private String getUsageTermsText() {
        return ""
            + "제1조 [고지의무]\n"
            + "제품 착용과 관련하여, 고객의 특이체질 등 사전에 고지하지 않은 사항으로 인한 피해는 하이모가 책임지지 않습니다. \n"
            + "\n"
            + "제2조 [대금지급]\n"
            + "계약금 및 잔금의 납부방법은 회사가 정한 절차에 따르며, 고객은 계약서에 기재된 금액 및 조건을 확인합니다.\n"
            + "\n"
            + "제3조 [제품제작 및 인도]\n"
            + "제품의 제작기간과 인도예정일은 계약 당시 안내한 기준을 따르되, 개별 제작 특성상 일부 조정될 수 있습니다.\n"
            + "\n"
            + "제4조 [교환/환불]\n"
            + "제품 특성 및 진행 상태에 따라 교환/환불 조건이 달라질 수 있으며, 관련 기준은 회사 규정 및 소비자보호 기준을 따릅니다.\n"
            + "\n"
            + "제5조 [AS 및 사후관리]\n"
            + "무상/유상 AS 기준, 횟수, 적용범위는 계약 내용 및 회사 정책에 따르며, 계약서에 기재된 무상 AS 횟수를 우선 적용합니다.\n"
            + "\n"
            + "제6조 [기타]\n"
            + "본 계약서에 명시되지 않은 사항은 관련 법령 및 일반 상관례에 따릅니다.";
    }
}