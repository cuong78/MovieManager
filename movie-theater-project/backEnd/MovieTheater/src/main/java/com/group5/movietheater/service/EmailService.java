package com.group5.movietheater.service;

import jakarta.mail.MessagingException;

public interface EmailService {
    void sendEmail(String to, String subject, String text);

    void sendEmailWithAttachment(String to, String subject, String text, byte[] attachment, String attachmentName)
            throws MessagingException;
}
