import java.time.*;

/**
 * CS 18000 Group Project -- Payment Class
 *
 * Basic Payment class which handles "psuedo payment processing"
 *
 * Payment processing is a fieldless class which handles payment processing by just verifying that the card details
 * of are digits, valid length and the expiry is not expired based on the local system's time.
 *
 * @author Jacob Young, L27
 *
 * @version November 9, 2025
 *
 */


public class Payment implements PaymentInterface {

    /**
     * Basic payment constructor. Has no fields which needs to be instantiated
     */
    public Payment() {

    }

    /**
     * Method which verifies if a card number is valid, if not throws an InvalidCardDetailsException
     * @param card String which should represent the card number
     * @throws InvalidCardDetailsException Error should be thrown if the card number is invalid
     */
    public void cardValid(String card) throws InvalidCardDetailsException {
        // Check if the card number is not null, contains only digits, and is between 13 and 19 digits long
        if (card == null || !card.matches("\\d{13,19}")) {
            throw new InvalidCardDetailsException("Card number must contain only digits " +
                    "and be between 13 and 19 digits long.");
        }
    }

    /**
     * Method which verifies if the three number CVV code is valid,if not throws an InvalidCardDetailsException
     * @param CVV Three number security code
     * @throws InvalidCardDetailsException Error should be thrown if CVV is invalid
     */
    public void cardCVVValid(String CVV) throws InvalidCardDetailsException {
        if (CVV == null || (!CVV.matches("\\d{3}") && !CVV.matches("\\d{4}"))) {
            throw new InvalidCardDetailsException("CVV must be a 3 or 4-digit number.");
        }
    }

    /**
     * Method which verifies if the expiry number is valid, if not throws an InvalidCardDetailsException
     * @param expiry expiration date of the card
     * @throws InvalidCardDetailsException Error should be thrown if the date is invalid
     */

    public void cardExpiryDateValid(String expiry) throws InvalidCardDetailsException {
        // Regular expression for validating MM/YY or MM/YYYY format
        String regex = "^(0[1-9]|1[0-2])/(\\d{2}|\\d{4})$";

        // Check if the expiry date matches the regex
        if (expiry == null || !expiry.matches(regex)) {
            throw new InvalidCardDetailsException("Invalid expiration date format. Expected MM/YY or MM/YYYY.");
        }

        // Parse the expiration date
        String[] parts = expiry.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = Integer.parseInt(parts[1]);

        // If year is 2 digits, convert it to 4 digits (e.g., "23" -> "2023")
        if (parts[1].length() == 2) {
            year += 2000;  // Assumes the year is within the 2000s
        }

        // Get the current date
        LocalDate currentDate = LocalDate.now();

        // Create a LocalDate for the expiration date
        // Day of month is irrelevant, so it is set to the last day of the month
        YearMonth expiryYearMonth = YearMonth.of(year, month);
        LocalDate expiryDate = expiryYearMonth.atEndOfMonth();

        // Compare current date with expiration date
        if (expiryDate.isBefore(currentDate)) {
            throw new InvalidCardDetailsException("Card has expired.");
        }
    }
}
