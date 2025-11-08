/**
 * SeatNotFoundException
 *
 * Exception for when a seat does not exist
 * When a user tries to execute an operation on a seat that does not exist, this error will be thrown.
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 8, 2025
 */

public class SeatNotFoundException extends Exception implements CustomErrorInterface {
    public SeatNotFoundException(String message) {
        super(message);
    }

}
