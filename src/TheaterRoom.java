/**
 * CS 18000 Group Project -- TheaterRoom interface
 *
 * Interface describes the core functionalities needed for a singular theater object
 * Implementations should handle displaying the seating chart, creating row labels, getting seats and getting
 * specific seat strings
 *
 * @author Jacob Young, L27
 *
 * @version November 1, 2025
 *
 */

public interface TheaterRoom {
    // Interface for managing theater room functionalities. 
    
    void displaySeatingChart(); // Display the seating arrangement, prints the output to the console
    String rowLabelGenerator(int rowIndex); // Generates row lables. For rows beyond 26, will generate them as such.
    // Ex. 27th row would be 'AA', 28th 'AB', etc.
    Seat getSeat(String row, int seat) throws SeatNotFoundException; // Get details of a specific seat,
    // returns seat details as a String.
    // Must throw a SeatNotFoundException if it does not exist
    String getSeatString(String row, int seat); // Get details of a specific seat using row index, returns seat
    // details as a String.


    

}
