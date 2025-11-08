/**
 * SeatUnavailableException
 *
 * Exception for when a seat is unavailable, cannot be booked or cancel
 * When a user tries to execute an operation on a valid seat, but it fails due to the seat is in a specific state.
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 8, 2025
 */

public class SeatUnavailableException extends Exception implements CustomErrorInterface {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
