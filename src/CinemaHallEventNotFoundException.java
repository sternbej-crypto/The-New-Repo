/**
 * CS 18000 Group Project -- CinemaHallEventNotFound Exception
 *
 * Exception for when a CinemaHallMovieEvent does not exist
 * When a user tries to execute an operation on a CinemaHallmovieEvent that does not exist, this error will be thrown.
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 8, 2025
 */


public class CinemaHallEventNotFoundException extends RuntimeException {
    public CinemaHallEventNotFoundException(String message) {
        super(message);
    }
}
