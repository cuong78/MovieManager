package com.group5.movietheater.service;

public interface QRCodeService {
    byte[] generateQRCodeImage(String text, int width, int height) throws Exception;
}
