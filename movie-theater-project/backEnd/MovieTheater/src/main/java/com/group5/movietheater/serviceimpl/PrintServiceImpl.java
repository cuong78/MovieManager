package com.group5.movietheater.serviceimpl;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.OrientationRequested;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PrintServiceImpl implements com.group5.movietheater.service.PrintService {

    private static final int TICKET_WIDTH = 400;
    private static final int TICKET_HEIGHT = 600;
    private static final int QR_SIZE = 120;

    // Fix: Extract duplicate string literal as constant
    private static final String ARIAL_FONT = "Arial";

    @Override
    public List<String> getAvailablePrinters() {
        return Arrays.stream(PrintServiceLookup.lookupPrintServices(null, null))
                .map(PrintService::getName)
                .collect(Collectors.toList());
    }

    @Override
    public void printTicket(String printerName, Map<String, Object> ticketData) {
        try {
            // Tìm máy in
            PrintService printService = findPrintService(printerName);
            if (printService == null) {
                // Fix: Guard log statement with level check
                if (log.isErrorEnabled()) {
                    log.error("Printer not found: {}", printerName);
                }
                return;
            }

            // Tạo hình ảnh vé
            byte[] ticketImage = generateTicketImage(ticketData);

            // In vé
            printImageBytes(printService, ticketImage);

            if (log.isInfoEnabled()) {
                log.info("Ticket printed successfully for booking: {}", ticketData.get("bookingId"));
            }
        } catch (Exception e) {
            log.error("Error printing ticket: ", e);
        }
    }

    @Override
    public void printMultipleTickets(String printerName, List<Map<String, Object>> ticketsData) {
        for (Map<String, Object> ticketData : ticketsData) {
            printTicket(printerName, ticketData);
            try {
                // Delay giữa các lần in để tránh lỗi máy in
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Interrupted while printing multiple tickets", e);
                break;
            }
        }
    }

    @Override
    public byte[] generateTicketImage(Map<String, Object> ticketData) throws Exception {
        BufferedImage ticketImage = new BufferedImage(TICKET_WIDTH, TICKET_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = ticketImage.createGraphics();

        try {
            // Thiết lập background trắng
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, TICKET_WIDTH, TICKET_HEIGHT);

            // Thiết lập anti-aliasing
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Vẽ viền
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(5, 5, TICKET_WIDTH - 10, TICKET_HEIGHT - 10);

            // Header
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 20));
            g2d.drawString("MOVIE THEATER", 120, 40);

            // Đường kẻ ngang
            g2d.drawLine(20, 60, TICKET_WIDTH - 20, 60);

            // Thông tin phim
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 16));
            g2d.drawString("MOVIE:", 20, 90);
            g2d.setFont(new Font(ARIAL_FONT, Font.PLAIN, 14));
            String movieTitle = (String) ticketData.get("movieTitle");
            g2d.drawString(truncateText(movieTitle, 25), 20, 110);

            // Thời gian chiếu
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 16));
            g2d.drawString("SHOWTIME:", 20, 140);
            g2d.setFont(new Font(ARIAL_FONT, Font.PLAIN, 14));
            String showtime = (String) ticketData.get("showtime");
            g2d.drawString(showtime, 20, 160);

            // Thông tin khách hàng
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 16));
            g2d.drawString("CUSTOMER:", 20, 190);
            g2d.setFont(new Font(ARIAL_FONT, Font.PLAIN, 14));
            String customerName = (String) ticketData.get("customerName");
            g2d.drawString(truncateText(customerName, 25), 20, 210);

            // Phòng chiếu
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 16));
            g2d.drawString("ROOM:", 20, 240);
            g2d.setFont(new Font(ARIAL_FONT, Font.PLAIN, 14));
            String room = (String) ticketData.getOrDefault("room", "N/A");
            g2d.drawString(room, 100, 240);

            // Số ghế (font to và ở giữa)
            g2d.setFont(new Font(ARIAL_FONT, Font.BOLD, 48));
            FontMetrics fm = g2d.getFontMetrics();
            String seatNumber = "SEAT: " + ticketData.get("seatNumber");
            int seatWidth = fm.stringWidth(seatNumber);
            int seatX = (TICKET_WIDTH - seatWidth) / 2;
            g2d.drawString(seatNumber, seatX, 320);

            // Đường kẻ ngang trước QR
            g2d.setStroke(new BasicStroke(1));
            g2d.drawLine(20, 360, TICKET_WIDTH - 20, 360);

            // Tạo và vẽ QR code
            String bookingId = (String) ticketData.get("bookingId");
            BufferedImage qrImage = generateQRCode(bookingId, QR_SIZE, QR_SIZE);
            int qrX = (TICKET_WIDTH - QR_SIZE) / 2;
            g2d.drawImage(qrImage, qrX, 450, null);

            // Booking ID dưới QR
            g2d.setFont(new Font(ARIAL_FONT, Font.PLAIN, 12));
            fm = g2d.getFontMetrics();
            int bookingIdWidth = fm.stringWidth(bookingId);
            int bookingIdX = (TICKET_WIDTH - bookingIdWidth) / 2;
            g2d.drawString(bookingId, bookingIdX, 585);

        } finally {
            g2d.dispose();
        }

        // Chuyển đổi thành byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(ticketImage, "PNG", baos);
        return baos.toByteArray();
    }

    private BufferedImage generateQRCode(String text, int width, int height) throws WriterException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
    }

    private PrintService findPrintService(String printerName) {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService printService : printServices) {
            if (printService.getName().equals(printerName)) {
                return printService;
            }
        }
        return null;
    }

    private void printImageBytes(PrintService printService, byte[] imageBytes) throws PrintException, IOException {
        DocFlavor flavor = DocFlavor.INPUT_STREAM.PNG;
        Doc doc = new SimpleDoc(new ByteArrayInputStream(imageBytes), flavor, null);

        PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
        attributes.add(MediaSizeName.ISO_A4);
        attributes.add(OrientationRequested.PORTRAIT);

        DocPrintJob printJob = printService.createPrintJob();
        printJob.print(doc, attributes);
    }
}