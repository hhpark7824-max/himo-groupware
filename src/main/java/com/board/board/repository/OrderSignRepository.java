package com.board.board.repository;

import com.board.board.entity.OrderSign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderSignRepository extends JpaRepository<OrderSign, Long> {

    // ==================================================
    // [폐기(DISCARD)용] receiptType 없음
    // ==================================================

    // 서명 존재 여부 (중복 방지) - DISCARD는 이것만 사용
    boolean existsBySignTypeAndOderNo(String signType, String oderNo);

    // 서명 조회 (상세/미리보기용) - DISCARD는 이것만 사용
    Optional<OrderSign> findBySignTypeAndOderNo(String signType, String oderNo);

    // (PDF 출력용) 최신 1건 - DISCARD는 이것만 사용
    Optional<OrderSign> findTopBySignTypeAndOderNoOrderBySignDtDesc(String signType, String oderNo);

    // (PDF 출력용) 파일경로만 조회 - DISCARD는 이것만 사용
    @Query("select s.signFilePath from OrderSign s where s.signType = :signType and s.oderNo = :oderNo")
    Optional<String> findSignFilePath(
            @Param("signType") String signType,
            @Param("oderNo") String oderNo
    );

    // ==================================================
    // [인수(RECEIVE)용] receiptType 있음
    // - 인수는 receiptType별로 여러 건 존재 가능
    // ==================================================

    // receiptType 포함 최신 1건 조회 (RECEIVE PDF/조회용)
    Optional<OrderSign> findTopBySignTypeAndOderNoAndReceiptTypeOrderBySignDtDesc(
            String signType,
            String oderNo,
            String receiptType
    );

    // receiptType 포함 파일경로 조회 (RECEIVE PDF 다운로드용)
    @Query("""
        select s.signFilePath
          from OrderSign s
         where s.signType = :signType
           and s.oderNo   = :oderNo
           and s.receiptType = :receiptType
    """)
    Optional<String> findSignFilePathByReceiptType(
            @Param("signType") String signType,
            @Param("oderNo") String oderNo,
            @Param("receiptType") String receiptType
    );

    // receiptType 포함 존재 여부 (중복 방지용) - RECEIVE는 이것 사용
    boolean existsBySignTypeAndOderNoAndReceiptType(String signType, String oderNo, String receiptType);

    // receiptType 포함 단건 조회 - RECEIVE는 이것 사용
    Optional<OrderSign> findBySignTypeAndOderNoAndReceiptType(String signType, String oderNo, String receiptType);


    // ==================================================
    // (선택) 안전장치: findSignFilePath가 중복 데이터 있을 때 애매해질 수 있음
    // - DISCARD는 원칙상 1건이라 괜찮지만, 혹시라도 중복이 생길 수 있으면
    //   아래처럼 "최신 1건"만 가져오게 바꿀 수 있음.
    // ==================================================
    /*
    @Query("""
        select s.signFilePath
          from OrderSign s
         where s.signType = :signType
           and s.oderNo   = :oderNo
         order by s.signDt desc
    """)
    Optional<String> findSignFilePathLatest(
            @Param("signType") String signType,
            @Param("oderNo") String oderNo
    );
    */
}