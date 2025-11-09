import java.util.List;

/**
 * CS 18000 Group Project -- CinemaHallMovieEventInterface
 *
 * Interface which describes the core functionalities needed for CinemaHallMovieEvent
 * Implementations should handle basic getter methods, some setter functionalities for dynamic fields
 * This interface contains methods such as calculating the end time based on the start time, reserving seats, locking
 * and unlocking seats and as such.
 *
 * @author Jacob Young, Jade Driscoll, L27
 *
 * @version November 8, 2025
 *
 */

public interface CinemaHallMovieEventInterface {
    /**
     * Calculates the end time from the start time string and movie length (in minutes).
     * @param startTime String which represents the start time of the movie
     * @param movieLength integer which represents the length of the movie in minutes
     * @return String representing the end time in HH:mm format
     */
    String endTimeCalculator(String startTime, int movieLength);

    /**
     * Gets the CinemaHallReservations object associated with this event.
     * @return CinemaHallReservations object
     */
    CinemaHallReservations getCinemaHallReservations();

    /**
     * Gets the current number of available (unreserved) seats.
     * @return integer representing the amount of unbooked seats
     */
    int getAvailableSeats();

    /**
     * Gets the movie length in minutes.
     * @return integer value representing the length of the movie in minutes
     */
    int getMovieLength();

    /**
     * Gets the movie event start time.
     * @return String representing when the movie starts
     */
    String getStartTime();

    /**
     * Gets the date of the movie event.
     * @return String representing the date the movie event occurs
     */
    String getDate();

    /**
     * Reserves a seat in the cinema hall for this event.
     * @param row row of the Seat
     * @param seatNumber number of the seat
     * @return Seat object that was successfully reserved
     * @throws SeatNotFoundException if the seat does not exist
     * @throws SeatUnavailableException if the seat is already reserved
     */
    Seat seatReserver(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Cancels a reserved seat in the cinema hall for this event.
     * @param row row of the Seat
     * @param seatNumber number of the seat
     * @throws SeatNotFoundException if the seat does not exist
     * @throws SeatUnavailableException if the seat was not reserved
     */
    void seatCancellation(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Locks a seat in the cinema hall to prevent it from being booked.
     * @param row row of the seat to lock
     * @param seatNumber seat number of the seat to lock
     * @throws SeatNotFoundException if the seat does not exist
     */
    void seatLock(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Unlocks a seat in the cinema hall to allow it to be booked.
     * @param row row of the seat to unlock
     * @param seatNumber seat number of the seat to unlock
     * @throws SeatNotFoundException if the seat does not exist
     */
    void seatUnlock(String row, int seatNumber) throws SeatNotFoundException, SeatUnavailableException;

    /**
     * Gets the name of the movie being played.
     * @return String representing the movie name
     */
    String getMovieName();

    /**
     * Sets the name of the movie being played.
     * @param movieName String representing the movie name
     */
    void setMovieName(String movieName);

    /**
     * Gets the base ticket price for the movie event.
     * @return double representing the base ticket price
     */
    double getBaseTicketPrice();

    /**
     * Sets the base ticket price for the movie event.
     * @param baseTicketPrice double representing the base ticket price
     */
    void setBaseTicketPrice(double baseTicketPrice);

    /**
     * Gets the current ticket price for the movie event.
     * @return double representing the current ticket price
     */
    double getCurrentTicketPrice();

    /**
     * Gets the end time of the movie event in HH:mm format.
     * @return String representing the end time
     */
    String getEndtimeString();

    /**
     * Gets a string representation of the movie event
     * @return String which represents the movie event
     */

    String toString();

    /**
     * Updates the price based on days until reservation and availability of theater
     * P1 = 1.1B | T <= 28 days
     * P1 = 0.9B | T > 56 days
     * else P1 = B
     * P2 = [((Available Seats / Total Seats) * 0.002) + 0.9] * B
     * P = (P1 + P2) / 2
     */
    void updatePrice();


    /**
     * Method attempts to mass book the parameter amount of integer seats
     * @param numberOfSeats number of seats to book
     * @return SeatList of the booked seats
     * @throws SeatUnavailableException Error is returned if the requested seats to book is greater
     * than the actual seats available to book in the theater
     *
     */

    List<Seat> massBookMethod(int numberOfSeats)throws SeatUnavailableException;

}
