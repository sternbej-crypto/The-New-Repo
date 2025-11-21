import java.io.File;
import java.util.ArrayList;

/**
 * CS 18000 Group Project -- CinemaHallMovieSchedule Interface
 *
 * Represents the structure of a Cinema Hall movie schedule.
 * A CinemaHallMovieSchedule manages a collection of movie events and the associated
 * file containing information about those events.
 * Implementing classes should handle event lookup, addition, and removal.
 *
 * @author Jacob Young
 *
 * @version November 4, 2025
 */

public interface CinemaHallMovieScheduleInterface {
    /**
     * Gets the list of movie events in this schedule.
     *
     * @return ArrayList of CinemaHallMovieEvent objects
     */
    ArrayList<CinemaHallMovieEvent> getMovieEvents();

    /**
     * Gets the file associated with this movie schedule.
     *
     * @return File object representing the movie event file
     */
    File getMovieFile();

    /**
     * Finds a specific CinemaHallMovieEvent based on movie name, date, and start time.
     *
     * @param movieName name of the movie
     * @param date date of the movie event
     * @param startTime start time of the movie event
     * @return CinemaHallMovieEvent object if found
     * @throws CinemaHallEventNotFoundException if no matching event is found
     */

    CinemaHallMovieEvent findCinemaHallMovieEvent(String movieName, String date, String startTime, int theaterNumber)
            throws CinemaHallEventNotFoundException;

    /**
     * Adds a CinemaHallMovieEvent to the schedule.
     *
     * @param event CinemaHallMovieEvent object to be added
     */
    void addMovieEvent(CinemaHallMovieEvent event);

    /**
     * Removes a CinemaHallMovieEvent from the schedule.
     *
     * @param event CinemaHallMovieEvent object to be removed
     */
    void removeMovieEvent(CinemaHallMovieEvent event);


    /**
     * Simple getter method which returns the opening hours of the theater
     * @return Returns the opening hours of the theater
     */
    String getOpeningHours();

    /**
     * Simple getter method which returns the closing hours of the theater
     * @return returns the closing hours of the theater
     */
    String getClosingHours();

    /**
     * Simple setter method which sets the opening hours of the theater
     * @param openingHours String which represents the opening hours
     * @throws IllegalArgumentException Throws exception when Illegal argument was thrown
     */
    void setOpeningHours(String openingHours) throws IllegalArgumentException;


    /**
     * Simple setter method which sets the opening hours of the theater
     * @param closingHours String which represents the closing hours
     * @throws IllegalArgumentException throws exception when illegal argument is thrown
     */

    void setClosingHours(String closingHours) throws IllegalArgumentException;

    /**
     * String method which prints out the entire schedule of movie events as a String.
     * @return String which represents the schedule of movies
     */

    String toString();
    // Should display the information of the CinemaHallMovieEvents row by row
}
