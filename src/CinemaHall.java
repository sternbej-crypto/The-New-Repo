import java.util.List;
import java.io.*;
import java.util.ArrayList;
/**
 * CS 18000 Group Project -- CinemaHall class
 *
 * Each CinemaHall object represents a specific CinemaHall and its seating arrangement
 *
 * The CinemaHall object stores attributes such as its theater room number, its total rows, its seats per row, and the
 * theater's total seats. Rows have a string value such as A, B, ... AA, AB value associated with them. This class also
 * contains basic methods to get attributes, but to also compare Cinema hall objects. It also has methods to get
 * specifically requested seats from its seating arrangement and to display its seating arrangement.
 *
 * @author Jacob Young, L27
 *
 * @version November 2, 2025
 *
 */

public class CinemaHall implements TheaterRoom {

    protected int theaterRoomNumber; // Theater room number
    protected int totalRows; // Total number of rows in the cinema hall
    protected int seatsPerRow; // Number of seats per row
    protected ArrayList<ArrayList<Seat>> seatsArray; // 2D ArrayList representing the seating arrangement
    protected int totalSeats; // Represents the total amount of seats available in the CinemaHall
    
    /**
     * Constructor to initialize CinemaHall with given theater room number, total rows, and seats per row
     * @param theaterRoomNumber integer representing the theater room number
     * @param totalRows integer representing the total number of rows
     * @param seatsPerRow integer representing the number of seats per row
     */


    public CinemaHall(int theaterRoomNumber, int totalRows, int seatsPerRow) {
        this.theaterRoomNumber = theaterRoomNumber;
        this.totalRows = totalRows;
        this.totalSeats = seatsPerRow * totalRows;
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
        this.theaterRoomNumber = -1;
        this.totalRows = -1;
        this.seatsArray = new ArrayList<>();
        this.seatsPerRow = -1;
        this.totalSeats = 0;
        
    }

    /**
     * Method to generate row labels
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
                // Concatenates the result of the next recursive call with the character for the current rowIndex
                // mod 26
        }
    }

    /**
     * Getter method to get details of a specific seat
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns requested Seat object
     */

    public Seat getSeat(String row, int seat) throws SeatNotFoundException {
        try {
            row = row.toUpperCase(); // Converts the row label to uppercase to maintain consistency
            int rowIndex = getRowIndex(row);
            // Calls the get rowIndex method to convert the row label to its corresponding index
            if (rowIndex < 0 || rowIndex >= totalRows) {
                throw new SeatNotFoundException("Row '" + row + "' does not exist in this cinema hall.");
            }

            // Validate seat number
            if (seat <= 0 || seat > seatsPerRow) {
                throw new SeatNotFoundException("Seat number " + seat + " in row " + row + " does not exist in " +
                        "this cinema hall.");
            }


            Seat targetSeat = seatsArray.get(rowIndex).get(seat - 1);
            // Accesses the seat from the 2D ArrayList using the rowIndex and seat number (adjusted for 0-based index)
            return targetSeat;
        } catch (IndexOutOfBoundsException e) {
            throw new SeatNotFoundException("Row '" + row + "' does not exist in this cinema hall.");
        }

    }

    /**
     * Getter method to get details of a specific seat as a String
     * @param row String representing the row of the seat
     * @param seat integer representing the seat number
     * @return Returns requested Seat details as a String
     */

    public String getSeatString(String row, int seat) {

        try {
            Seat targetSeat = getSeat(row, seat);
            return targetSeat.toString();
        } catch (SeatNotFoundException e) {
            return "Error: " + e.getMessage();
        }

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
     * 'O' indicates available seats(which is all seats)
     */

    public void displaySeatingChart() {

        for (int i = 0; i < seatsArray.size(); i++) {
            ArrayList<Seat> row = seatsArray.get(i);
            for (int j = 0; j < row.size(); j++) {
                Seat seat = row.get(j);
                System.out.print(String.format("%s%d: %s ", seat.row, seat.seatNumber, "[O]"));
            }
            System.out.println(); // New line after each row
        }
        
    }

    /**
     * Simple getter method to get TheaterRoomNumber
     * @return integer value that represents the TheaterRoomNumber
     */

    public int getTheaterRoomNumber() {
        return theaterRoomNumber;
    }

    /**
     * Method checks to see if the CinemaHall is the same as the one in the parameter
     * @param cinemaHall CinemaHall to check for equality
     * @return returns true if the same and false if not the same
     */

    public boolean checkIfSameCinemaHall(CinemaHall cinemaHall) {
        if (cinemaHall.getTheaterRoomNumber() == this.getTheaterRoomNumber()) {
            return true;
        }
        return false;
    }

    /**
     * Simple getter method which returns the amount of seats in the CinemaHall
     * @return integer value that represents total amount of seats in CinemaHall
     */

    public int getTotalSeats() {
        return totalSeats;
    }

    /**
     * Simple getter method which returns the seats per row in CinemaHall
     * @return integer value that represents the seats per row
     */

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    /**
     * Simple getter method which returns total rows in the CinemaHall
     * @return integer value that represents the total amount of rows in the CinemaHall
     */

    public int getTotalRows() {
        return totalRows;
    }

    /**
     * Simple getter method to return the seats array
     * @return SeatsArray which represents to seat in the theater
     */

    public ArrayList<ArrayList<Seat>> getSeatsArray() {
        return seatsArray;
    }


    //TODO: Add a comment that explains what the purpose of the methods and what it is for

    /**
     * Stores cinemaHall objects in a .ser file (as of now, this method assumes we are writing
     * cinemaHall objects one at a time[DOESN'T WORK - overwrites - must make list first and 
     * write entire list at one time, rather than from a list of cinemaHall objects)
     */

    public void cinemaHallWrite () {
        try (FileOutputStream fos = new FileOutputStream("CinemaHallObjects.ser"); //can be any file
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            out.writeObject(this);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            //tentative;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Retrieves cinemaHall objects from CinemaHallObjects.ser file and returns all cinemaHalls
     * w/ their toString
     */
    
     public String cinemaHallGet() {
         String toReturn = "";
         try (FileInputStream fis = new FileInputStream("CinemaHallObjects.ser");
              ObjectInputStream ois = new ObjectInputStream(fis);) {
             List<CinemaHall> hall = new ArrayList<>();
             while(true) {
                 try {
                     CinemaHall myHall = (CinemaHall) ois.readObject();
                     if(myHall == null) {
                         break;
                     }
                     hall.add(myHall);
                 } catch (EOFException e) {
                     break;
                 }
             }
             for (int i = 0; i < hall.size(); i++) {
                 toReturn = toReturn + hall.get(i).toString();
             }
         } catch (FileNotFoundException e) {
             e.printStackTrace();
         } catch (Exception e) {
             e.printStackTrace();
         } finally {
             return toReturn;
         }
     }

}
