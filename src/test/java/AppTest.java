import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

public class AppTest {

    @Test
    void testValidOTP() {
        assertTrue(App.validateOTP("123456"), "OTP exactly 123456 should pass validation");
    }

    @Test
    void testInvalidOTPAttempts() {
        assertFalse(App.validateOTP("111111"), "Incorrect OTP should fail");
        assertFalse(App.validateOTP("12345"), "Short OTP should fail");
        assertFalse(App.validateOTP("abcdef"), "Alphabetic OTP should fail");
        assertFalse(App.validateOTP(""), "Empty OTP should fail");
        assertFalse(App.validateOTP(null), "Null OTP should fail");
    }

    @Test
    void testValidNewPassword() {
        assertTrue(App.validateNewPassword("SecurePass123"), "Passwords >8 chars should pass");
        assertTrue(App.validateNewPassword("12345678"), "Passwords exactly 8 chars should pass");
    }

    @Test
    void testInvalidNewPassword() {
        assertFalse(App.validateNewPassword("short"), "Passwords <8 chars should fail");
        assertFalse(App.validateNewPassword(""), "Empty password should fail");
        assertFalse(App.validateNewPassword(null), "Null password should fail");
    }
    
    @Test
    void testEmailValidation() {
        assertTrue(App.validateEmail("test@example.com"), "Standard email valid");
        assertFalse(App.validateEmail("testexample.com"), "Missing @ should fail");
        assertFalse(App.validateEmail("test@example"), "Missing domain dot should fail");
    }
}
