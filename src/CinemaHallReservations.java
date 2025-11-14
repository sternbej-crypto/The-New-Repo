import java.io.Serializable;
import java.util.ArrayList;

/**
 * CS 18000 Group Project -- CinemaHallReservations class
 *
 * CinemaHallReservations object represents a cinema hall, but has additional methods for tracking which sits have
 * been reserved.
 *
 * As it extends the CinemaHall object, it contains much of the methods and attributes of its superclass, however it
 * has an additional field which represents the amount of unbooked seats in the theater. It also overrides the display
 * seating arrangement to display which seats are reserved and which are not. There are also methods to book, cancel
 * and display which seats are available to reserve.
 *
 * @author Jacob Young, L27
 *
 * @version November 2, 2025
 *
 */

public class CinemaHallReservations extends CinemaHall implements CinemaHallReservationsInterface, Serializable {

    protected int availableSeats; // Integer represents the amount of unbooked seats left

    CinemaHallReservations(int theaterNumber, int totalRows, int seatsPerRow) {
        super(theaterNumber, totalRows, seatsPerRow);
        availableSeats = getTotalSeats(); // total amount of unbooked seats should be equal to total seats in the
        // theater as no one has booked seats initially
    }


    /**
     * Method to display the seating chart of the cinema hall
     * 'O' indicates available seats, 'X' indicates booked seats, 'L' indicates seat locked out
     */
    @Override
    public void displaySeatingChart() {

        for (int i = 0; i < seatsArray.size(); i++) {
            ArrayList<Seat> row = seatsArray.get(i);
            for (int j = 0; j < row.size(); j++) {
                Seat seat = row.get(j);
                String availiability = "[O]";
                if (seat.isLockedOut()) {
                    // If the seat is locked out, mark it as unavailable
                    availiability = "[L]";
                } else if (!seat.isAvailable) {
                    // If the seat is not available, mark it as booked
                    availiability = "[X]";
                }

                System.out.print(String.format("%s%d: %s ", seat.row, seat.seatNumber, availiability));
            }
            System.out.println(); // New line after each row
        }
    }

    /**
     * Method to book selected seats. Returns true if booking is successful and false if not.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if booking is successful, false otherwise
     *
     * IMPORTANT NOTE: This method does not check if the int types is actually an int
     * (e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public void bookSeats(String row, int seat) throws SeatNotFoundException, SeatUnavailableException {
        // First try to get the seat to ensure it exists
        Seat targetSeat = getSeat(row, seat); // Will throw a SeatNotFoundException if the method runs into that error

        if (!getSeat(row, seat).isAvailable()) {
            // If the seat is not available, throw the SeatUnavailableException
            throw new SeatUnavailableException("Seat is not available, cannot book");
        }

        if (getSeat(row, seat).isLockedOut()) {
            throw new SeatUnavailableException("Seat is locked, cannot book");
        }

        getSeat(row, seat).setAvailability(false); // Mark the seat as booked
        availableSeats =  availableSeats - 1;
    }

    /**
     * Method to cancel a booking. Returns true if cancellation is successful and false if not.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if cancellation is successful, false otherwise
     * @throws SeatNotFoundException Throws a seat not found exception is a seat is not found(does not exist)
     * @throws SeatUnavailableException Throws seat unavailable exception
     *
     * IMPORTANT NOTE: This method does not check if the int types is actually an int
     * (e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public void cancelBooking(String row, int seat) throws SeatNotFoundException, SeatUnavailableException {
        // First try to get the seat to ensure it exists
        Seat targetSeat = getSeat(row, seat); // Will throw a SeatNotFoundException if the method runs into that error


        if (getSeat(row, seat).isAvailable()) {
            throw new SeatUnavailableException("Seat is not not booked, cannot cancel reservation on an open seat.");
        }

        if (getSeat(row, seat).isLockedOut()) {
            throw new SeatUnavailableException("Seat is locked, cannot cancel reservation on an open seat.");
        }

        getSeat(row, seat).setAvailability(true); // Mark the seat as unbooked
        availableSeats = availableSeats + 1;

    }

    /**
     * Method to check if a specific seat is available. Returns true if available, false otherwise.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if the seat is available, false if booked
     * @throws SeatNotFoundException Throws a seat not found exception is a seat is not found(does not exist)
     *
     *
     */

    public boolean isSeatAvailable(String row, int seat) throws SeatNotFoundException {
        return getSeat(row, seat).isAvailable(); // Will throw a SeatNotFoundException if seat is not found
    }

    /**
     * Simple getter method to get the total available seats in the theater
     * @return integer represents the total available seats in the theater
     */

    public int getAvailableSeats() {
        return availableSeats;
    }

    /**
     * Method decreases the seats in the movie by one
     */

    public void reduceSeats() {
        this.availableSeats = this.availableSeats - 1;
        this.totalSeats = this.totalSeats - 1;
    }

    /**
     * Method increases the seats in the movie by one
     */

    public void increaseSeats() {
        this.availableSeats = this.availableSeats + 1;
        this.totalSeats = this.totalSeats + 1;
    }



}
