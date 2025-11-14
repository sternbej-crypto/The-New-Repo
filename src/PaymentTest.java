import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CS 18000 Group Project -- PaymentTest class
 *
 * this program tests that all the Payment class works as intended, throwing the correct errors and working as intended.
 * It uses Junit testing to accomplish this
 *
 * @author Jacob Young, L27
 *
 * @version November 9, 2025
 *
 */

public class PaymentTest {
    Payment paymentTest =  new Payment();

    @BeforeEach
    void setUp() {
        this.paymentTest = new Payment();
    }

    @Test
    void cardTest() {
        // Tests if the card validation is working by catching and throwing errors for invalid cards and working as
        // intended for "functional" cards

        // Should be a valid card which throws no errors
        paymentTest.cardValid("1234567890123");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardValid("123"), "should throw" +
                "InvalidCardDetailsException as card is too short!");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardValid("A13413241341"), "Should" +
                "throw InvalidCardDetailsExceptions card contains letters!");
    }

    @Test
    void cvvTest() {
        // Tests if the CVV validation is catching nonvalid CVV numbers and throwing errors

        // Should be a valid CVV which throws no errors
        paymentTest.cardCVVValid("123");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardValid("12345"), "should throw" +
                "InvalidCardDetailsException as CVV is too long!");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardValid("a31"), "Should" +
                "throw InvalidCardDetailsExceptions CVV contains letters!");
    }

    @Test
    void cardExpiryTest() {


        paymentTest.cardExpiryDateValid("10/30");
        paymentTest.cardExpiryDateValid("10/2030");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardExpiryDateValid("1234/31"),
                "should throw InvalidCardDetailsException as expiry is too long!");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardExpiryDateValid("a31/31"),
                "Should throw InvalidCardDetailsExceptions expiry contains letters!");

        assertThrows(InvalidCardDetailsException.class, ()-> paymentTest.cardExpiryDateValid("07/23"),
                "Should throw InvalidCardDetailsExceptions as card has expired!");

    }
}
