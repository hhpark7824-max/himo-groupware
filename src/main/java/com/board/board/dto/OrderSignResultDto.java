package com.board.board.dto;

import lombok.Data;

@Data
public class OrderSignResultDto {
    private Long signId;
    private String signType;
    private String saupjang;
    private String saupjangName;
    private String mbsNo;
    private String mbsName;
    private String oderNo;
    private String signDt;
    private String confirmUserName;
    private String filePath;

    // 검색용 필드
    private String startDate;
    private String endDate;
}