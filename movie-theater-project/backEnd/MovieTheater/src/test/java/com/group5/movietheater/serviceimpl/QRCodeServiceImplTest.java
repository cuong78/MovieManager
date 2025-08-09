package com.group5.movietheater.serviceimpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class QRCodeServiceImplTest {

    @InjectMocks
    private QRCodeServiceImpl qrCodeService;

    // ============== GENERATE QR CODE IMAGE TESTS ==============

    @Test
    void testGenerateQRCodeImage_WhenValidInputs_ShouldReturnByteArray() throws Exception {
        // Arrange
        String text = "Hello World";
        int width = 200;
        int height = 200;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify it's a valid PNG by checking PNG signature
        // PNG files start with bytes: 137, 80, 78, 71, 13, 10, 26, 10
        assertEquals(-119, result[0]); // 137 as signed byte = -119
        assertEquals(80, result[1]);   // 'P'
        assertEquals(78, result[2]);   // 'N'
        assertEquals(71, result[3]);   // 'G'
    }

    @Test
    void testGenerateQRCodeImage_WhenEmptyText_ShouldThrowException() {
        // Arrange
        String text = "";
        int width = 100;
        int height = 100;

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            qrCodeService.generateQRCodeImage(text, width, height);
        });
        assertTrue(exception instanceof IllegalArgumentException);
        assertTrue(exception.getMessage().contains("Found empty contents"));
    }

    @Test
    void testGenerateQRCodeImage_WhenLongText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "This is a very long text that should still be encoded into a QR code successfully. " +
                     "The QR code should be able to handle this amount of text without any issues. " +
                     "Let's make it even longer to test the limits of the QR code generation.";
        int width = 300;
        int height = 300;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenSpecialCharacters_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "!@#$%^&*()_+-=[]{}|;':\",./<>?`~àáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿ";
        int width = 250;
        int height = 250;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenUnicodeText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "这是中文测试 🎬🍿 Thử nghiệm tiếng Việt 日本語テスト ภาษาไทย";
        int width = 200;
        int height = 200;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenMinimumSize_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "Test";
        int width = 21; // Minimum QR code size
        int height = 21;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenLargeSize_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "Large QR Code Test";
        int width = 1000;
        int height = 1000;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
        
        // Large image should have more bytes
        assertTrue(result.length > 1000);
    }

    @Test
    void testGenerateQRCodeImage_WhenRectangleSize_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "Rectangle QR Code";
        int width = 300;
        int height = 150;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenNullText_ShouldThrowException() {
        // Arrange
        String text = null;
        int width = 200;
        int height = 200;

        // Act & Assert
        assertThrows(Exception.class, () -> {
            qrCodeService.generateQRCodeImage(text, width, height);
        });
    }

    @Test
    void testGenerateQRCodeImage_WhenZeroWidth_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "Test";
        int width = 0;
        int height = 200;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenZeroHeight_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "Test";
        int width = 200;
        int height = 0;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenNegativeWidth_ShouldThrowException() {
        // Arrange
        String text = "Test";
        int width = -100;
        int height = 200;

        // Act & Assert
        assertThrows(Exception.class, () -> {
            qrCodeService.generateQRCodeImage(text, width, height);
        });
    }

    @Test
    void testGenerateQRCodeImage_WhenNegativeHeight_ShouldThrowException() {
        // Arrange
        String text = "Test";
        int width = 200;
        int height = -100;

        // Act & Assert
        assertThrows(Exception.class, () -> {
            qrCodeService.generateQRCodeImage(text, width, height);
        });
    }

    @Test
    void testGenerateQRCodeImage_WhenURLText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "https://www.example.com/movie-theater/booking?id=12345&seat=A1";
        int width = 200;
        int height = 200;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenJSONText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "{\"movieId\":123,\"seatNumber\":\"A1\",\"bookingTime\":\"2025-07-25T10:30:00\",\"customerName\":\"John Doe\"}";
        int width = 250;
        int height = 250;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenNumericText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "1234567890";
        int width = 150;
        int height = 150;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenSingleCharacter_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "A";
        int width = 100;
        int height = 100;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_WhenWhitespaceText_ShouldReturnValidQRCode() throws Exception {
        // Arrange
        String text = "   ";
        int width = 100;
        int height = 100;

        // Act
        byte[] result = qrCodeService.generateQRCodeImage(text, width, height);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        
        // Verify PNG signature
        assertEquals(-119, result[0]);
        assertEquals(80, result[1]);
        assertEquals(78, result[2]);
        assertEquals(71, result[3]);
    }

    @Test
    void testGenerateQRCodeImage_DifferentSizes_ShouldProduceDifferentFileSizes() throws Exception {
        // Arrange
        String text = "Same text for different sizes";
        
        // Act
        byte[] small = qrCodeService.generateQRCodeImage(text, 50, 50);
        byte[] medium = qrCodeService.generateQRCodeImage(text, 200, 200);
        byte[] large = qrCodeService.generateQRCodeImage(text, 500, 500);

        // Assert
        assertNotNull(small);
        assertNotNull(medium);
        assertNotNull(large);
        
        // Larger images should generally have more bytes
        assertTrue(small.length < medium.length);
        assertTrue(medium.length < large.length);
    }
}
