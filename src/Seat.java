/**
 * Seat class representing a seat in a theater
 * Attributes include row, seat number, theater room number, availability, and seat type
 * Provides methods to get and set these attributes, as well as a toString method for representation 
 */

public class Seat {
    String row; // String representing the row of the seat
    int rowIndex; // integer representing the index of the row
    int seatNumber; // integer representing the seat number
    int theaterRoomNumber; // integer representing the theater room number
    boolean isAvailable; // boolean representing if the seat is available or not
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
     * @param isAvailable boolean representing if the seat is available or not
     */

    public void setAvailability(boolean isAvailable) {
        this.isAvailable = isAvailable;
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
        return String.format("Seat %s%d in Theater Room %d\nAvailability: %s ", row, seatNumber, theaterRoomNumber, availability);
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

}