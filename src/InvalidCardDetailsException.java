/**
 * CS 18000 Group Project -- InvalidCardDetailsException
 *
 * Exception should be thrown when the user inputs invalid payment card details. Should be used in conjunction with
 * classes that implement the Payment interface
 *
 * @author Jacob Young, L27
 *
 * @version November 9, 2025
 *
 */

public class InvalidCardDetailsException extends RuntimeException implements CustomErrorInterface {
    public InvalidCardDetailsException(String message) {
        super(message);
    }
}
