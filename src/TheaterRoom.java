/**
 * TheaterRoom interface defining methods for managing a theater room
 * Includes methods for displaying seating chart, booking and cancelling seats, checking seat availability, and generating row labels
 * Also includes methods for retrieving seat details
 */
public interface TheaterRoom {
    // Interface for managing theater room functionalities. 
    
    void displaySeatingChart(); // Display the seating arrangement, prints the output to the console
    String rowLabelGenerator(int rowIndex); // Generates row lables. For rows beyond 26, will generate them as such. Ex. 27th row would be 'AA', 28th 'AB', etc.
    Seat getSeat(String row, int seat); // Get details of a specific seat, returns seat details as a String.
    String getSeatString(String row, int seat); // Get details of a specific seat using row index, returns seat details as a String.


    

}
