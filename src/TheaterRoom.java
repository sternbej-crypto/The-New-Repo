
public interface TheaterRoom {
    // Interface for managing theater room functionalities. 
    
    void displaySeatingChart(); // Display the seating arrangement, prints the output to the console
    void viewAvailableSeats(); // View available seats for booking, prints the output to the console
    boolean bookSeats(String row, int seat); // Book selected seats, returns true if booking is successful.
    boolean cancelBooking(String row, int seat); // Cancel a booking, returns true if cancellation is successful.
    boolean isSeatAvailable(String row, int seat); // Check if a specific seat is available, returns true if available.
    String rowLabelGenerator(int rowIndex); // Generates row lables. For rows beyond 26, will generate them as such. Ex. 27th row would be 'AA', 28th 'AB', etc.
    String getSeat(String row, int seat); // Get details of a specific seat, returns seat details as a String.


    

}
