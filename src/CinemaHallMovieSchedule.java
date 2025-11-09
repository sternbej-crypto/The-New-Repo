import java.io.*;
import java.util.ArrayList;
import java.util.*;

/**
 * CS 18000 Group Project -- CinemaHallMovieSchedule class
 *
 * Each CinemaHallMovieSchedule object represents a specific schedule of movie events for a cinema hall
 *
 * The CinemaHallMovieSchedule object stores attributes such as an array of movie events and a file containing
 * movie event information. This class contains a constructor to initialize these attributes.
 *
 * @author Jacob Young, L27
 *
 * @version November 4, 2025
 *
 */

public class CinemaHallMovieSchedule implements CinemaHallMovieScheduleInterface {

    ArrayList<CinemaHallMovieEvent> movieEvents;
    File movieFile;



    /**
     * Constructor for CinemaHallMovieSchedule with 2 parameters. One parameteris an array of CinmemaHallMovieEvent
     * objects and the other is a File object representing the movie event file.
     * @param movieEvents list of movie events
     * @param movieFile file with movie information
     */

    public CinemaHallMovieSchedule(ArrayList<CinemaHallMovieEvent> movieEvents, File movieFile) {
        this.movieEvents = movieEvents;
        this.movieFile = movieFile;
    }

    /**
     * Constructor for CinemaHallMovieSchedule with 1 parameter. The parameter is a File object representing the 
     * movie event file.
     * @param movieFile file with movie information
     */

    public CinemaHallMovieSchedule(File movieFile) {
        this.movieEvents = new ArrayList<>();
        this.movieFile = movieFile;
    }
    
    /**
     * Simple getter method to get the list of movie events
     * @return ArrayList of CinemaHallMovieEvent objects
     */

    public ArrayList<CinemaHallMovieEvent> getMovieEvents() {
        return movieEvents;
    }

    /**
     * Simple getter method to get the movie file
     * @return File object representing the movie event file
     */

    public File getMovieFile() {
        return movieFile;
    }

    /**
     * Method to find a specific CinemaHallMovieEvent based on movie name, date, and start time
     * @param movieName name of movie
     * @param date date of movie event
     * @param startTime start time of movie event
     * @return CinemaHallMovieEvent object if found, null otherwise
     */

    public CinemaHallMovieEvent findCinemaHallMovieEvent(String movieName, String date, String startTime)
            throws CinemaHallEventNotFoundException {
        for (CinemaHallMovieEvent event : movieEvents) {
            if (event.getMovieName().equals(movieName) &&
                event.getDate().equals(date) &&
                event.getStartTime().equals(startTime)) {
                return event;
            }
        }
        throw new CinemaHallEventNotFoundException("CinemaHallEvent does not exist"); // Return null if no matching event is found
    }

    /**
     * Method to add a CinemaHallMovieEvent to the movieEvents list
     * @param event CinemaHallMovieEvent object to be added
     */

    public void addMovieEvent(CinemaHallMovieEvent event) {
        movieEvents.add(event);
    }

    /**
     * Method to remove a CinemaHallMovieEvent from the movieEvents list
     * @param event
     */

    public void removeMovieEvent(CinemaHallMovieEvent event) {
        movieEvents.remove(event);
    }
    
}
