/**
 * TheaterRoom interface defining methods for managing a theater room
 * Includes methods for displaying seating chart, booking and cancelling seats, checking seat availability, and generating row labels
 * Also includes methods for retrieving seat details
 */
public interface TheaterRoom {
    // Interface for managing theater room functionalities. 
    
    void displaySeatingChart(); // Display the seating arrangement, prints the output to the console
    boolean bookSeats(String row, int seat); // Book selected seats, returns true if booking is successful.
    boolean cancelBooking(String row, int seat); // Cancel a booking, returns true if cancellation is successful.
    boolean isSeatAvailable(String row, int seat); // Check if a specific seat is available, returns true if available.
    String rowLabelGenerator(int rowIndex); // Generates row lables. For rows beyond 26, will generate them as such. Ex. 27th row would be 'AA', 28th 'AB', etc.
    Seat getSeat(String row, int seat); // Get details of a specific seat, returns seat details as a String.
    String getSeatString(String row, int seat); // Get details of a specific seat using row index, returns seat details as a String.


    

}
