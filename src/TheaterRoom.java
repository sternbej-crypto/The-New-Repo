import java.util.ArrayList;

/**
 * CS 18000 Group Project -- TheaterRoom interface
 *
 * Interface describes the core functionalities needed for a singular theater object
 * Implementations should handle displaying the seating chart, creating row labels, getting seats and getting
 * specific seat strings
 *
 * @author Jacob Young, L27
 *
 * @version November 8, 2025
 *
 */

public interface TheaterRoom {
    // Interface for managing theater room functionalities. 

    // Gets a specific seat object based on row label and seat number
    Seat getSeat(String row, int seat) throws SeatNotFoundException;

    // Returns the seat information as a String
    String getSeatString(String row, int seat);

    // Displays the entire seating chart for the cinema hall
    void displaySeatingChart();

    // Returns the theater room number
    int getTheaterRoomNumber();

    // Checks if the given CinemaHall object is the same as this one
    boolean checkIfSameCinemaHall(CinemaHall cinemaHall);

    // Returns the total number of seats in the cinema hall
    int getTotalSeats();

    // Returns how many seats there are per row
    int getSeatsPerRow();

    // Returns the total number of rows in the cinema hall
    int getTotalRows();

    // Returns the 2D seat array representing all seats in the cinema hall
    ArrayList<ArrayList<Seat>> getSeatsArray();

    // Writes the movie information for this cinema hall to a file


    void cinemaHallWrite();

    String cinemaHallGet();


}
