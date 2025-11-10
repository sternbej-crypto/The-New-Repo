/**
 * CS 18000 Group Project -- CinemaHallNotFound Exception
 *
 * This exception is thrown when a CinemaHall is not found/does not exist.
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 8, 2025
 */

public class CinemaHallNotFoundException extends RuntimeException implements CustomErrorInterface {
    public CinemaHallNotFoundException(String message) {
        super(message);
    }
}
