import java.lang.reflect.Array;
import java.util.ArrayList;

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
     * @return String representing the seat details
     */

    public String getSeat(String row, int seat) {
        row = row.toUpperCase(); // Converts the row label to uppercase to maintain consistency
        int rowIndex = getRowIndex(row);
        // Calls the get rowIndex method to convert the row label to its corresponding index
        System.out.println("Row Index: " + rowIndex); // Debugging line to check the row index value
        Seat targetSeat = seatsArray.get(rowIndex).get(seat - 1);
        // Accesses the seat from the 2D ArrayList using the rowIndex and seat number (adjusted for 0-based index)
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


    public void displaySeatingChart() {
        // Implementation here
    }

    public void viewAvailableSeats() {
        // Implementation here
    }
    
    public boolean bookSeats(String row, int seat) {
        // Implementation here
        return false;
    }

    public boolean cancelBooking(String row, int seat) {
        // Implementation here
        return false;
    }

    public boolean isSeatAvailable(String row, int seat) {
        // Implementation here
        return false;
    }



    public static void main(String[] args) {
        System.out.println("Cinema Hall is operational.");
        CinemaHall hall = new CinemaHall(12, 30, 20);
        System.out.println(hall.getSeat("AC", 15));
        
    }
    
}
