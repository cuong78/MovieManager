package com.group5.movietheater.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "payment.vietqr")
public class VietQrConfig {

    // Tài khoản nhận tiền
    private String bankCode;
    private String accountNo;
    private String accountName;
}
