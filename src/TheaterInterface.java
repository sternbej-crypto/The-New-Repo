import java.util.*;

/**
 * CS 18000 Group Project -- TheaterInterface
 *
 * The class which implements this method will represent a group of CinemaHalls
 *
 * The class which implements should contain a basic constructor and methods to handle the objects in the array in order
 * to handle/manipulate the CinemahHall objects in the array.
 *
 * @author Jacob Young, L27
 *
 * @version November 2, 2025
 *
 */

public interface TheaterInterface {

    /**
     * Simple getter method which returns the entire list of the CinemaHalls which represents the theater
     * @return List<CinemaHall> represents all the theaters in the CinemaHalls
     */

    List<CinemaHall> getCinemaHalls();

    /**
     * Simple method which finds the CinemaHall with the given integer which should represent the theater number to find
     * @param theaterNumber Theater number to search for
     * @return CinemaHall which with the inputted number(if found)
     */

    CinemaHall findCinemaHall(int theaterNumber) throws CinemaHallNotFoundException;

    /**
     * Adds the CinemaHall object into the array storing the CinemaHallObjects
     * @param cinemaHall CinemaHall object to add in the array
     **/

    void addCinemaHall(CinemaHall cinemaHall);

    /**
     * Method which removes the specified CinemaHall based on its TheaterNumber
     * @param theaterNumber Theater Number to remove
     * @throws CinemaHallNotFoundException Error if the given CinemaHall does not found.
     */

    void removeCinemaHall(int theaterNumber) throws CinemaHallNotFoundException;


    // Basic setters and getters for the field theaterName
    void setTheaterName(String theaterName);

    String getTheaterName();


}
