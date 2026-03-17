package com.board.board.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignSaveRequest {

    private String signType;
    private String mbsNo;
    private String oderNo;
    private String consentText;
    private String signatureDataUrl;

    private String confirmUser;

    private String receiptType;
}