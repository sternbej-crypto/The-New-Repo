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
 * @version November 1, 2025
 *
 */

public class CinemaHallReservations extends CinemaHall {

    protected int availableSeats; // Integer represents the amount of unbooked seats left

    CinemaHallReservations(int theaterNumber, int totalRows, int seatsPerRow) {
        super(theaterNumber, totalRows, seatsPerRow);
        availableSeats = getTotalSeats(); // total amount of unbooked seats should be equal to total seats in the
        // theater as no one has booked seats initially
    }


    /**
     * Method to display the seating chart of the cinema hall
     * 'O' indicates available seats, 'X' indicates booked seats
     */
    @Override
    public void displaySeatingChart() {

        for (int i = 0; i < seatsArray.size(); i++) {
            ArrayList<Seat> row = seatsArray.get(i);
            for (int j = 0; j < row.size(); j++) {
                Seat seat = row.get(j);
                String availiability = "[O]";
                if (!seat.isAvailable) {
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
     * IMPORTANT NOTE: This method does not check if the int types is actually an int(e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public boolean bookSeats(String row, int seat) {
        try {
            // First try to get the seat to ensure it exists
            Seat targetSeat = getSeat(row, seat);
        } catch (Exception e) {
            return false;
        }

        if (!getSeat(row, seat).isAvailable()) {
            // If the seat is not available, return false
            return false;
        }
        getSeat(row, seat).setAvailability(false); // Mark the seat as booked
        availableSeats =  availableSeats - 1;
        return true;
    }

    /**
     * Method to cancel a booking. Returns true if cancellation is successful and false if not.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if cancellation is successful, false otherwise
     *
     * IMPORTANT NOTE: This method does not check if the int types is actually an int(e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public boolean cancelBooking(String row, int seat) {
        try {
            // First try to get the seat to ensure it exists
            Seat targetSeat = getSeat(row, seat);
        } catch (Exception e) {
            return false;
        }


        if (getSeat(row, seat).isAvailable()) {
            // If the seat is available, return false
            return false;
        }


        getSeat(row, seat).setAvailability(true); // Mark the seat as booked
        availableSeats = availableSeats + 1;
        return true;

    }

    /**
     * Method to check if a specific seat is available. Returns true if available, false otherwise.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if the seat is available, false if booked
     *
     * IMPORTANT NOTE: This method does not check if the int types is actually an int(e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public boolean isSeatAvailable(String row, int seat) {
        // No error checking
        return getSeat(row, seat).isAvailable();
    }

    /**
     * Simple getter method to get the total available seats in the theater
     * @return integer represents the total available seats in the theater
     */

    public int getAvailableSeats() {
        return availableSeats;
    }
}
