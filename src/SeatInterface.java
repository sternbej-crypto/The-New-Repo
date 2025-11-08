/**
 * CS 18000 Group Project -- TheaterRoom interface
 *
 * Interface which describes the core functionalities needed for a seat object
 * Implementations should handle basic getter methods, some setter functionalities for dynamic fields
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 8, 2025
 */

public interface SeatInterface {
    public String getRow();
    // Simple getter method which returns the row of the seat
    public int getSeatNumber();
    // Simple getter method which returns the seat number
    public int getTheaterRoomNumber();
    // Simple getter method which returns the theater room number
    public int getRowIndex();
    // Simple getter method which the rowIndex
    public boolean isAvailable();
    // simple getter method which returns the boolean representing if the seat is available or not
    public void setRow(String row);
    // simple setter method which sets the row
    public void setSeatNumber(int seatNumber);
    // simple setter method which sets the seat number
    public void setTheaterRoomNumber(int theaterRoomNumber);
    // simple setter method which sets theater room number
    public void setRowIndex(int rowIndex);
    // simple setter method which sets the row index
    public void setAvailability(boolean available);
    // simple setter method which sets the availability
    public String toString();
    // method which returns a string represnentation of the seat
    // overrides the default to string method
    public boolean isSeatEqual(Seat seat);
    // simple method which checks if the Seat object in the parameter is equal to the seat
    // which this object was called on
    public boolean isLockedOut();
    // simple getter method which returns the boolean representing if this seat is locked out
    public void setLockedOut(boolean lockedOut);
    // simple setter method which sets the lockedOut field to the parameter

}
