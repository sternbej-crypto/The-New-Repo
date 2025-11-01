
import java.util.ArrayList;

/**
 * CinemaHall class implementing TheaterRoom interface
 * Manages seating arrangement, booking, and cancellation of seats in a cinema hall
 */

public class CinemaHall implements TheaterRoom {

    int TheaterRoomNumber; // Theater room number
    int totalRows; // Total number of rows in the cinema hall
    int seatsPerRow; // Number of seats per row
    ArrayList<ArrayList<Seat>> seatsArray; // 2D ArrayList representing the seating arrangement

    /**
     * Constructor to initialize CinemaHall with given theater room number, total rows, and seats per row
     * @param theaterRoomNumber integer representing the theater room number
     * @param totalRows integer representing the total number of rows
     * @param seatsPerRow integer representing the number of seats per row
     */


    public CinemaHall(int theaterRoomNumber, int totalRows, int seatsPerRow) {
        this.TheaterRoomNumber = theaterRoomNumber;
        this.totalRows = totalRows;
        this.seatsArray = new ArrayList<>();
        this.seatsPerRow = seatsPerRow;
        // Initialize seats

        for (int i = 0; i < totalRows; i++) {
            ArrayList<Seat> row = new ArrayList<>(); // creates the the nested arraylist for each row
            seatsArray.add(row);

            for (int j = 0; j < seatsPerRow; j++) {

                String rowLabel = rowLabelGenerator(i); // Generate row label
                int rowIndex = i + 1; // Row index starts from 1

                int seatNumber = j + 1; // Seat numbers start from 1
                Seat seat = new Seat(rowLabel, rowIndex, seatNumber, theaterRoomNumber);
                row.add(seat);
            }
        }
    }

    /**
     * Default constructor initializing TheaterRoomNumber and totalRows to -1
     * Represents an invalid CinemaHall
     */

    public CinemaHall() {
        this.TheaterRoomNumber = -1;
        this.totalRows = -1;
        this.seatsArray = new ArrayList<>();
        this.seatsPerRow = -1;
    }

    /**
     * Helper method to generate row labels beyond 'Z'
     * Ex. 26th row would be 'AA', 27th 'AB', etc.
     * Uses recursion to build the additional row labels. 
     * Keeps calling the itself until the rowIndex is less than 26.
     * @param rowIndex
     * @return String representing additional row labels
     */

    public String rowLabelGenerator(int rowIndex) {
        if (rowIndex < 26) {
            return String.valueOf((char) ('A' + rowIndex));
        } else {
            return rowLabelGenerator(rowIndex/26 - 1) + String.valueOf((char) ('A' + (rowIndex % 26)));
                // Contacatenates the result of the next recursive call with the character for the current rowIndex mod 26
        }
    }

    /**
     * Getter method to get details of a specific seat
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns requested Seat object
     */

    public Seat getSeat(String row, int seat) {
        row = row.toUpperCase(); // Converts the row label to uppercase to maintain consistency
        int rowIndex = getRowIndex(row);
        // Calls the get rowIndex method to convert the row label to its corresponding index
        Seat targetSeat = seatsArray.get(rowIndex).get(seat - 1);
        // Accesses the seat from the 2D ArrayList using the rowIndex and seat number (adjusted for 0-based index)
        return targetSeat;
    }

    /**
     * Getter method to get details of a specific seat as a String
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns requested Seat details as a String
     */

    public String getSeatString(String row, int seat) {
        Seat targetSeat = getSeat(row, seat);
        return targetSeat.toString();
    }

    /**
     * Helper method to convert row label to its corresponding index
     * Subtracting 'A' from the character gives its position in the alphabet
     * Reminder: 'A' = 65 in ASCII
     * Simple Exmaple: 'C' - 'A' = 2(Represents the 3rd row)
     * @param row
     * @return integer representing the index of the row
     */
    
    public int getRowIndex(String row) {
    int index = 0;
    for (int i = 0; i < row.length(); i++) {
        char rowLetter = row.charAt(i);
        // shift previous value by 26 and add current character value
        index = index * 26 + (rowLetter - 'A' + 1);
        }
    return index - 1; // convert to zero-based index
    }
    
    /**
     * Method to display the seating chart of the cinema hall
     * 'O' indicates available seats, 'X' indicates booked seats
     */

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
            // If the seat is not available, return false
            return false;
        }
        getSeat(row, seat).setAvailability(true); // Mark the seat as booked
        return true;
    }

    /**
     * Method to check if a specific seat is available. Returns true if available, false otherwise.
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns true if the seat is available, false otherwise
     * 
     * IMPORTANT NOTE: This method does not check if the int types is actually an int(e.g., negative numbers, zero, etc.)
     * May need error handling in the future to account for some invalid inputs.
     */

    public boolean isSeatAvailable(String row, int seat) {
        // No error checking
        return getSeat(row, seat).isAvailable();
    }


    /**
     * Main method for testing purposes
     */
    public static void main(String[] args) {
        System.out.println("Cinema Hall is operational.");
        CinemaHall hall = new CinemaHall(12, 30, 20);
        System.out.println(hall.getSeatString("AC", 15));
        hall.displaySeatingChart();
        boolean booking = hall.bookSeats("AD",10);
        System.out.println(booking); // expected true
        hall.displaySeatingChart();
        boolean booking2 = hall.bookSeats("AD",10);
        System.out.println(booking2); // expected false
        boolean cancel = hall.cancelBooking("AD",10);
        System.out.println(cancel); // expected true
        hall.displaySeatingChart();
        boolean cancel2 = hall.cancelBooking("AD",10);
        System.out.println(cancel2); // expected false

    }
    
}
