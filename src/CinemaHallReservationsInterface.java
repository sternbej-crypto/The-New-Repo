/**
 * CS 18000 Group Project -- CinemaHallReservations Interface
 *
 * Interface which describes the core functionalities needed for CinemaHallReservations
 * Implementations should handle basic getter methods, some setter functionalities for dynamic fields
 * This interface contains additional methods for reserving and cancelling bookings. It has an overridden version of the
 * display seating chart which can show locked and reserved seats
 *
 * @author Jacob Young, L27
 *
 * @version November 8, 2025
 *
 */

public interface CinemaHallReservationsInterface {
    /**
     * Displays the seating chart of the cinema hall.
     * 'O' indicates available seats, 'X' indicates booked seats, 'L' indicates locked seats.
     */
    void displaySeatingChart();

    /**
     * Books a selected seat.
     *
     * @param row  String representing the row of the seat
     * @param seat integer representing the seat number
     * @throws SeatNotFoundException if the seat does not exist
     * @throws SeatUnavailableException if the seat is not available (booked or locked)
     */
    void bookSeats(String row, int seat) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Cancels a booking for a specific seat.
     *
     * @param row  String representing the row of the seat
     * @param seat integer representing the seat number
     * @throws SeatNotFoundException if the seat does not exist
     * @throws SeatUnavailableException if the seat is not booked or is locked
     */
    void cancelBooking(String row, int seat) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Checks if a specific seat is available.
     *
     * @param row  String representing the row of the seat
     * @param seat integer representing the seat number
     * @return true if available, false otherwise
     * @throws SeatNotFoundException if the seat does not exist
     */
    boolean isSeatAvailable(String row, int seat) throws SeatNotFoundException;

    /**
     * Gets the total number of available seats in the cinema hall.
     *
     * @return integer representing the number of available seats
     */
    int getAvailableSeats();
}
