import java.util.Scanner;

/**
 * MovieTheaterServerInterface
 *
 * Interface to be used by MovieTheaterServer.java
 *
 * @author Jade Driscoll & Juwon Adeyiolu, L27
 *
 * @version Nov. 21, 2025
 */
public interface MovieTheaterServerInterface {
    //todo: comments on the expected behavior of the server interface
    static void main(String[] args) {

    }
    void run();

    static void setPrice(Scanner scan) {
    }

    static String createTheater(String theaterName) {
        return "SUCCESS|" + theaterName + " created successfully!";
    }

    static String createCinemaHall(int theaterRoomNumber, int totalRows, int seatsPerRow) {
        return "Success: " + theaterRoomNumber + " created successfully!";
    }

    static String deleteCinemaHall(int theaterRoomNumber) {
        return "Success: " + theaterRoomNumber + " deleted successfully!";
    }

    static String createSchedule() {
        return "SUCCESS|Movie Schedule created successfully!";
    }

    static void massBookSeats(Scanner scan, String adminUsername) {

    }

    static void lockSeat(Scanner scan) {

    }

    static String createEvent(int cinemaHallNumber, int movieLength, String startTime, String date,
                              String movieName, double baseTicketPrice) {
        return "SUCCESS|Movie Schedule created successfully!";
    }

    static String removeEvent(int cinemaHallNumber, String movieName, String date, String startTime) {
        return "SUCCESS|Movie Schedule removed successfully!";
    }
}