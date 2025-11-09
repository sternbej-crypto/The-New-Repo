/**
 * CS 18000 Group Project -- PaymentInterface interface
 *
 * Payment interface should be implemented as a "psuedo" interface, meaning that it should check card details are valid,
 * but does not actually process payments(using third party API)
 *
 * @author Jacob Young, L27
 *
 * @version November 9, 2025
 *
 */


public interface PaymentInterface {

    // Method should check if the card number is valid, if not throws an InvalidCardDetailsException
    void cardValid(String card) throws InvalidCardDetailsException;

    // Method should check if a card CVV is valid, if not throws an InvalidCardDetailsException
    void cardCVVValid(String cvv) throws InvalidCardDetailsException;

    // Method should check if a card expiry is valid, if not throw InvalidCardDetailsException
    void cardExpiryDateValid(String expiry) throws InvalidCardDetailsException;

}
