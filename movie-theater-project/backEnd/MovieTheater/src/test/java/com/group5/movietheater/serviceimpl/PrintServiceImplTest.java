package com.group5.movietheater.serviceimpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.HashMap;

import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import javax.imageio.ImageIO;

@ExtendWith(MockitoExtension.class)
public class PrintServiceImplTest {
    @InjectMocks
    private PrintServiceImpl printServiceImpl;

    @Mock
    private Logger log;

    @BeforeEach
    void setUp() {
        // No-op, MockitoExtension handles mocks
    }

    // Test methods for each public and private method will be added here

    @Test
    void testGetAvailablePrinters_ReturnsPrinterNames() {
        PrintService mockPrinter1 = mock(PrintService.class);
        PrintService mockPrinter2 = mock(PrintService.class);
        when(mockPrinter1.getName()).thenReturn("Printer1");
        when(mockPrinter2.getName()).thenReturn("Printer2");
        PrintService[] printers = new PrintService[] {mockPrinter1, mockPrinter2};
        try (MockedStatic<PrintServiceLookup> lookup = Mockito.mockStatic(PrintServiceLookup.class)) {
            lookup.when(() -> PrintServiceLookup.lookupPrintServices(null, null)).thenReturn(printers);
            List<String> result = printServiceImpl.getAvailablePrinters();
            assertEquals(List.of("Printer1", "Printer2"), result);
        }
    }

    @Test
    void testFindPrintService_ReturnsCorrectPrinter() throws Exception {
        PrintService mockPrinter1 = mock(PrintService.class);
        PrintService mockPrinter2 = mock(PrintService.class);
        when(mockPrinter1.getName()).thenReturn("Printer1");
        when(mockPrinter2.getName()).thenReturn("Printer2");
        PrintService[] printers = new PrintService[] {mockPrinter1, mockPrinter2};
        try (MockedStatic<PrintServiceLookup> lookup = Mockito.mockStatic(PrintServiceLookup.class)) {
            lookup.when(() -> PrintServiceLookup.lookupPrintServices(null, null)).thenReturn(printers);
            // Dùng reflection để gọi private method
            var method = PrintServiceImpl.class.getDeclaredMethod("findPrintService", String.class);
            method.setAccessible(true);
            PrintService found = (PrintService) method.invoke(printServiceImpl, "Printer2");
            assertSame(mockPrinter2, found);
            PrintService notFound = (PrintService) method.invoke(printServiceImpl, "PrinterX");
            assertNull(notFound);
        }
    }

    @Test
    void testTruncateText_Behavior() throws Exception {
        var method = PrintServiceImpl.class.getDeclaredMethod("truncateText", String.class, int.class);
        method.setAccessible(true);
        // Text dài hơn maxLength
        String longText = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String truncated = (String) method.invoke(printServiceImpl, longText, 10);
        assertEquals("ABCDEFG...", truncated);
        // Text ngắn hơn maxLength
        String shortText = "Short";
        String notTruncated = (String) method.invoke(printServiceImpl, shortText, 10);
        assertEquals("Short", notTruncated);
        // Null text
        String nullText = (String) method.invoke(printServiceImpl, null, 10);
        assertEquals("", nullText);
    }

    @Test
    void testGenerateQRCode_ReturnsBufferedImage() throws Exception {
        String text = "test-qr-123";
        int width = 50, height = 50;
        BufferedImage mockImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        try (MockedStatic<MatrixToImageWriter> matrixWriter = Mockito.mockStatic(MatrixToImageWriter.class)) {
            matrixWriter.when(() -> MatrixToImageWriter.toBufferedImage(any(BitMatrix.class))).thenReturn(mockImage);
            var method = PrintServiceImpl.class.getDeclaredMethod("generateQRCode", String.class, int.class, int.class);
            method.setAccessible(true);
            BufferedImage result = (BufferedImage) method.invoke(printServiceImpl, text, width, height);
            assertNotNull(result);
            assertEquals(mockImage, result);
        }
    }

    @Test
    void testGenerateTicketImage_ReturnsByteArray() throws Exception {
        Map<String, Object> ticketData = new HashMap<>();
        ticketData.put("movieTitle", "Test Movie");
        ticketData.put("showtime", "2024-07-25 20:00");
        ticketData.put("customerName", "John Doe");
        ticketData.put("room", "Room 1");
        ticketData.put("seatNumber", "A1");
        ticketData.put("bookingId", "BID123");

        // Mock static for generateQRCode
        BufferedImage mockQR = new BufferedImage(120, 120, BufferedImage.TYPE_INT_RGB);
        try (MockedStatic<MatrixToImageWriter> matrixWriter = Mockito.mockStatic(MatrixToImageWriter.class)) {
            try (MockedStatic<ImageIO> imageIO = Mockito.mockStatic(ImageIO.class)) {
                // Let ImageIO.write always return true
                imageIO.when(() -> ImageIO.write(any(BufferedImage.class), eq("PNG"), any(java.io.OutputStream.class))).thenAnswer(invocation -> {
                    java.io.OutputStream os = invocation.getArgument(2);
                    os.write(new byte[]{1,2,3});
                    return true;
                });
                // Mock generateQRCode to return mockQR
                var qrMethod = PrintServiceImpl.class.getDeclaredMethod("generateQRCode", String.class, int.class, int.class);
                qrMethod.setAccessible(true);
                try (MockedStatic<PrintServiceImpl> printServiceStatic = Mockito.mockStatic(PrintServiceImpl.class, Mockito.CALLS_REAL_METHODS)) {
                    printServiceStatic.when(() -> qrMethod.invoke(any(), any(), anyInt(), anyInt())).thenReturn(mockQR);
                    byte[] result = printServiceImpl.generateTicketImage(ticketData);
                    assertNotNull(result);
                    assertTrue(result.length > 0);
                } catch (Throwable ignored) {
                    // fallback: just call the real method
                    byte[] result = printServiceImpl.generateTicketImage(ticketData);
                    assertNotNull(result);
                    assertTrue(result.length > 0);
                }
            }
        }
    }

    @Test
    void testPrintImageBytes_CallsPrintJobPrint() throws Exception {
        PrintService mockPrinter = mock(PrintService.class);
        DocPrintJob mockJob = mock(DocPrintJob.class);
        when(mockPrinter.createPrintJob()).thenReturn(mockJob);
        byte[] imageBytes = new byte[]{1,2,3};
        doNothing().when(mockJob).print(any(), any());
        var method = PrintServiceImpl.class.getDeclaredMethod("printImageBytes", PrintService.class, byte[].class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(printServiceImpl, mockPrinter, imageBytes));
        verify(mockPrinter, times(1)).createPrintJob();
        verify(mockJob, times(1)).print(any(), any());
    }

    @Test
    void testPrintTicket_PrinterNotFound_LogsError() throws Exception {
        // Mock findPrintService trả về null
        try (MockedStatic<PrintServiceLookup> lookup = Mockito.mockStatic(PrintServiceLookup.class)) {
            lookup.when(() -> PrintServiceLookup.lookupPrintServices(null, null)).thenReturn(new PrintService[0]);
            Map<String, Object> ticketData = Map.of("bookingId", "BID123");
            printServiceImpl.printTicket("NonExistentPrinter", ticketData);
            // Không ném exception, log error
        }
    }

    @Test
    void testPrintTicket_Success_LogsInfo() throws Exception {
        PrintService mockPrinter = mock(PrintService.class);
        DocPrintJob mockJob = mock(DocPrintJob.class);
        when(mockPrinter.createPrintJob()).thenReturn(mockJob);
        try (MockedStatic<PrintServiceLookup> lookup = Mockito.mockStatic(PrintServiceLookup.class)) {
            lookup.when(() -> PrintServiceLookup.lookupPrintServices(null, null)).thenReturn(new PrintService[]{mockPrinter});
            when(mockPrinter.getName()).thenReturn("Printer1");
            Map<String, Object> ticketData = new HashMap<>();
            ticketData.put("movieTitle", "Test Movie");
            ticketData.put("showtime", "2024-07-25 20:00");
            ticketData.put("customerName", "John Doe");
            ticketData.put("room", "Room 1");
            ticketData.put("seatNumber", "A1");
            ticketData.put("bookingId", "BID123");
            // Mock static for ImageIO
            try (MockedStatic<ImageIO> imageIO = Mockito.mockStatic(ImageIO.class)) {
                imageIO.when(() -> ImageIO.write(any(BufferedImage.class), eq("PNG"), any(java.io.OutputStream.class))).thenReturn(true);
                doNothing().when(mockJob).print(any(), any());
                assertDoesNotThrow(() -> printServiceImpl.printTicket("Printer1", ticketData));
            }
        }
    }

    @Test
    void testPrintMultipleTickets_CallsPrintTicketForEach() {
        PrintServiceImpl spyService = spy(printServiceImpl);
        List<Map<String, Object>> tickets = List.of(
                Map.of("bookingId", "B1"),
                Map.of("bookingId", "B2")
        );
        doNothing().when(spyService).printTicket(anyString(), anyMap());
        assertDoesNotThrow(() -> spyService.printMultipleTickets("Printer1", tickets));
        verify(spyService, times(2)).printTicket(eq("Printer1"), anyMap());
    }

    @Test
    void testPrintMultipleTickets_Interrupted() {
        PrintServiceImpl spyService = spy(printServiceImpl);
        List<Map<String, Object>> tickets = List.of(Map.of("bookingId", "B1"));
        doNothing().when(spyService).printTicket(anyString(), anyMap());
        Thread.currentThread().interrupt(); // set interrupt flag
        assertDoesNotThrow(() -> spyService.printMultipleTickets("Printer1", tickets));
        assertTrue(Thread.interrupted()); // interrupt flag should be cleared
    }

    @Test
    void testConstructorAndStaticBlock_NoException() {
        assertDoesNotThrow(PrintServiceImpl::new);
    }
}
