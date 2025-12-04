import java.util.*;
import java.io.*;

/**
 * CS 18000 Group Project -- Seat class
 *
 * Each Seat class object represents a seat within a cinema hall.
 *
 * The Seat object stores information on its row, seat number, theater room number and whether it is available and
 * has been booked. The seat object also contains basic methods for checking and getting its attributes. There is an
 * overidden toString method  which returns a more detailed String representation of the seat. Another added is a method
 * to compare 2 seats and check if they are the same.
 *
 * @author Jacob Young, L27
 *
 * @version November 8, 2025
 *
 */

public class Seat implements SeatInterface, Serializable {
    protected String row; // String representing the row of the seat
    protected int rowIndex; // integer representing the index of the row
    protected int seatNumber; // integer representing the seat number
    protected int theaterRoomNumber; // integer representing the theater room number
    protected boolean isAvailable; // boolean representing if the seat is available or not
    protected boolean lockedOut;
    String seatType; // String representing the type of seat (e.g., Regular, VIP, etc.) (not implemented yet)

    /**
     * Seat constructor which initializes the row, seat number and theater room number
     *
     * @param row               String representing the row of the seat
     * @param rowIndex          integer representing the index of the row
     * @param seatNumber        integer representing the seat number
     * @param theaterRoomNumber integer representing the theater room number
     */

    public Seat(String row, int rowIndex, int seatNumber, int theaterRoomNumber) {
        this.row = row;
        this.rowIndex = rowIndex;
        this.seatNumber = seatNumber;
        this.theaterRoomNumber = theaterRoomNumber;
        this.isAvailable = true; // By default, the seat is available
        this.lockedOut = false; // By default, this seat is not locked out
    }

    /**
     * Default Seat constructor which initializes the row, seat number and theater room number to invalid values
     */
    public Seat() {
        this.row = "Invalid";
        this.rowIndex = 0;
        this.seatNumber = -1;
        this.theaterRoomNumber = -1;
        this.isAvailable = true;
    }

    /**
     * Simple getter method which returns the row of the seat
     *
     * @return String representing the row of the seat
     */

    public String getRow() {
        return row;
    }

    /**
     * Simple getter method which returns the seat number
     *
     * @return integer representing the seat number
     */

    public int getSeatNumber() {
        return seatNumber;
    }

    /**
     * Simple getter method which returns the theater room number
     *
     * @return integer representing the theater room number
     */

    public int getTheaterRoomNumber() {
        return theaterRoomNumber;
    }

    /**
     * Simple getter method which returns the index of the row
     *
     * @return integer representing the index of the row
     */

    public int getRowIndex() {
        return rowIndex;
    }

    /**
     * Simple getter method which returns if the seat is available or not
     *
     * @return boolean representing if the seat is available or not
     */

    public boolean isAvailable() {
        return isAvailable;
    }

    /**
     * Simple setter method which sets the row of the seat
     *
     * @param row String representing the row of the seat
     */

    public void setRow(String row) {
        this.row = row;
    }

    /**
     * Simple setter method which sets the seat number
     *
     * @param seatNumber integer representing the seat number
     */

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }


    /**
     * Simple setter method which sets the theater room number
     *
     * @param theaterRoomNumber integer representing the theater room number
     */

    public void setTheaterRoomNumber(int theaterRoomNumber) {
        this.theaterRoomNumber = theaterRoomNumber;
    }

    /**
     * Simple setter method which sets the availability of the seat
     *
     * @param available boolean representing if the seat is available or not
     */

    public void setAvailability(boolean available) {
        this.isAvailable = available;
    }

    /**
     * Simple setter method which sets the index of the row
     *
     * @param rowIndex integer representing the index of the row
     */

    public void setRowIndex(int rowIndex) {
        this.rowIndex = rowIndex;
    }

    /**
     * Override toString method to provide a string representation of the seat
     *
     * @return String representing the seat
     */
    @Override // Override toString method to provide a string representation of the seat
    public String toString() {
        String availability = "";
        if (isAvailable) {
            availability = "Available";
        } else {
            availability = "Not Available";
        }
        return String.format("Seat %s%d in Theater Room %d\nAvailability: %s ",
                row, seatNumber, theaterRoomNumber, availability);
        // Example output: "Seat A1 in Theater Room 1\nAvailable: true"
    }

    /**
     * Method to check if this seat object is the same as the one given in the parameter
     * @param seat seat to check if it is equal to this seat
     * @return true if seats are equal and false if not
     */

    public boolean isSeatEqual(Seat seat) {
        if (this.getSeatNumber() == seat.getSeatNumber() && theaterRoomNumber == seat.getTheaterRoomNumber()
                && this.getRow().equals(seat.getRow()) && this.getRowIndex() == seat.getRowIndex()) {
            return true;
        }
        return false;
    }

    /**
     * Simple getter method which returns if a seat is locked out
     * @return boolean value representing the locked out status of the seat
     */

    public boolean isLockedOut() {
        return lockedOut;
    }

    /**
     * Simple setter which can change if a seat is locked or not locked out
     * @param lockedOut Boolean value which will determine if the seat is locked out
     */

    public void setLockedOut(boolean lockedOut) {
        this.lockedOut = lockedOut;
    }

}
