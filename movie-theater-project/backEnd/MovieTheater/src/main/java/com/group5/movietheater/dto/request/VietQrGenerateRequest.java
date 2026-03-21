package com.group5.movietheater.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VietQrGenerateRequest {

    private String bankCode;
    private String bankAccount;
    private String userBankName;
    private String content;
    private Integer qrType;
    private Long amount;
    private String orderId;
    private String transType;
}
