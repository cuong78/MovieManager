package com.group5.movietheater.dto.request;

import lombok.Data;

@Data
public class VietQrCallbackRequest {

    private String bankaccount;
    private Long amount;
    private String transType;
    private String content;
    private String transactionid;
    private Long transactiontime;
    private String referencenumber;
    private String orderId;
    private String terminalCode;
    private String subTerminalCode;
    private String serviceCode;
    private String urlLink;
    private String sign;
}
