package com.board.board.service;

import com.board.board.entity.OrderSign;
import com.board.board.repository.OrderSignRepository;
import com.board.board.util.SignImageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;



@Service
@RequiredArgsConstructor
public class OrderSignSaveService {

    private final OrderSignRepository orderSignRepository;

    // ERP FTP 홈 경로 (DB에서 읽어도 되지만, 지금은 고정)
    private static final String FTP_HOME_PATH = "/Disuse_order/Sign/";

    @Transactional(rollbackFor = Exception.class)
    public void saveSign(
            String signType,
            String mbsNo,
            String oderNo,
            String oderDt,            // YYYYMMDD
            String signText,
            String base64Image,
            String userId,
            String ip
    ) throws Exception {

        //  중복 서명 방지
        if (orderSignRepository.existsBySignTypeAndOderNo(signType, oderNo)) {
            throw new IllegalStateException("이미 서명된 오더입니다.");
        }

        //  YYYY-MM 디렉터리
        String yymm = oderDt.substring(0, 4) + "-" + oderDt.substring(4, 6);

        //  파일 경로
        String filePath = FTP_HOME_PATH + yymm + "/" + oderNo + "_sign.jpg";

        //  이미지 파일 생성
        SignImageUtil.saveBase64Image(base64Image, filePath);

        //  DB INSERT
        OrderSign sign = new OrderSign();
        sign.setSignType(signType);
        sign.setMbsNo(mbsNo);
        sign.setOderNo(oderNo);
        sign.setSignText(signText);
        sign.setSignFilePath(filePath);
        sign.setSignDt(LocalDateTime.now());
        sign.setSignUser(userId);
        sign.setSignIp(ip);

        orderSignRepository.save(sign);
    }
}
