import java.io.*;
import java.util.ArrayList;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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

public class CinemaHallMovieSchedule implements CinemaHallMovieScheduleInterface, Serializable {

    ArrayList<CinemaHallMovieEvent> movieEvents;
    File movieFile;

    String openingHours;
    String closingHours;



    /**
     * Constructor for CinemaHallMovieSchedule with 4 parameters. One parameter isan array of CinmemaHallMovieEvent
     * objects and the other is a File object representing the movie event file.
     * @param movieEvents list of movie events
     * @param movieFile file with movie information
     */

    public CinemaHallMovieSchedule(ArrayList<CinemaHallMovieEvent> movieEvents, File movieFile, String openingHours,
                                   String closingHours) {
        this.movieEvents = movieEvents;
        this.movieFile = movieFile;
        this.openingHours = openingHours;
        this.closingHours = closingHours;
    }

    /**
     * Constructor for CinemaHallMovieSchedule with 3 parameters. One is the movie file, opening hours and closing hours
     * @param movieFile file with movie information
     *
     */

    public CinemaHallMovieSchedule(File movieFile, String openingHours,
                                   String closingHours) {
        this.movieEvents = new ArrayList<>();
        this.movieFile = movieFile;
        this.openingHours = openingHours;
        this.closingHours = closingHours;
    }

    /**
     * Empty constructor to be called if a CinemaHallMovieSchedule object needs to be
     * initialized with none of the fields filled out
     */
    public CinemaHallMovieSchedule() {
        this.movieEvents = new ArrayList<>();
        this.movieFile = null;
        this.openingHours = null;
        this.closingHours = null;
    }



    /**
     * Constructor for CinemaHallMovieSchedule with 1 parameter. The parameter is a File object representing the
     * movie event file.
     *
     * @param events
     * @param movieFile file with movie information
     */

    public CinemaHallMovieSchedule(ArrayList<CinemaHallMovieEvent> events, File movieFile) {
        this.movieEvents = events;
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
     * @param theaterNumber theaterNumber the event is in
     * @return CinemaHallMovieEvent object if found, null otherwise
     */

    public CinemaHallMovieEvent findCinemaHallMovieEvent(String movieName, String date, String startTime,
                                                         int theaterNumber)
            throws CinemaHallEventNotFoundException {
        for (CinemaHallMovieEvent event : movieEvents) {
            if (event.getMovieName().equals(movieName) &&
                    event.getDate().equals(date) &&
                    event.getStartTime().equals(startTime) && event.getTheaterNumber() == theaterNumber) {
                return event;
            }
        }
        throw new CinemaHallEventNotFoundException("CinemaHallEvent does not exist");
        // Return null if no matching event is found
    }

    /**
     * Method to add a CinemaHallMovieEvent to the movieEvents list
     * @param event CinemaHallMovieEvent object to be added
     */

    public synchronized void addMovieEvent(CinemaHallMovieEvent event) {
        movieEvents.add(event);
        sortMovieEvents();
    }

    /**
     * Method to remove a CinemaHallMovieEvent from the movieEvents list
     * @param event
     */

    public synchronized void removeMovieEvent(CinemaHallMovieEvent event) {
        movieEvents.remove(event);
        sortMovieEvents();
    }


    /**
     * Simple getter value which gets the opening hours
     * @return String which represents the opening hours of the theater
     */

    public String getOpeningHours() {
        return openingHours;
    }

    /**
     * Simple setter method for the opening hours of the theater
     * @param openingHours String which represents the opening hours
     * @throws IllegalArgumentException Throws this error when the time is not a valid time imput
     */

    public synchronized void setOpeningHours(String openingHours) throws IllegalArgumentException {
        // Validate the time format
        if (openingHours.matches("^([01]?[0-9]|2[0-3]):([0-5]?[0-9])$")) {
            // Split the input time into hours and minutes
            String[] timeParts = openingHours.split(":");
            int hours = Integer.parseInt(timeParts[0]);
            int minutes = Integer.parseInt(timeParts[1]);

            // Check if hours are between 00 and 23, and minutes between 00 and 59
            if (hours >= 0 && hours <= 23 && minutes >= 0 && minutes <= 59) {
                if (closingHours != null) {
                    int openingMinutes = convertToMinutes(openingHours);
                    int closingMinutes = convertToMinutes(closingHours);

                    if (openingMinutes >= closingMinutes) {
                        throw new IllegalArgumentException("Opening hours cannot be after or the same" +
                                " as closing hours.");
                    }
                }
            } else {
                throw new IllegalArgumentException("Invalid time input. Hours must be between " +
                        "00 and 23, and minutes between 00 and 59.");
            }
            this.openingHours = openingHours;
        } else {
            throw new IllegalArgumentException("Invalid time format. Time must be in HH:mm format.");
        }
    }

    /**
     * Simple getter method which sets the closing hours
     * @return String which represents the closing hours
     */

    public String getClosingHours() {
        return closingHours;
    }

    /**
     * Simple setter method which sets the closing hours
     * @param closingHours String which represents the closing hours
     * @throws IllegalArgumentException Exception thrown when inputs is invalid
     */

    public synchronized void setClosingHours(String closingHours) throws IllegalArgumentException {
        // Validate the time format
        if (closingHours.matches("^([01]?[0-9]|2[0-3]):([0-5]?[0-9])$")) {
            // Split the input time into hours and minutes
            String[] timeParts = closingHours.split(":");
            int hours = Integer.parseInt(timeParts[0]);
            int minutes = Integer.parseInt(timeParts[1]);

            // Check if hours are between 00 and 23, and minutes between 00 and 59
            if (hours >= 0 && hours <= 23 && minutes >= 0 && minutes <= 59) {
                // Ensure closing time is after opening time
                if (openingHours != null) {
                    int openingMinutes = convertToMinutes(openingHours);
                    int closingMinutes = convertToMinutes(closingHours);

                    if (closingMinutes <= openingMinutes) {
                        throw new IllegalArgumentException(
                                "Closing hours cannot be before or the same as opening hours.");
                    }
                }
                this.closingHours = closingHours; // Set the time if valid
            } else {
                throw new IllegalArgumentException("Invalid time input. Hours must be between " +
                        "00 and 23, and minutes between 00 and 59.");
            }
        } else {
            throw new IllegalArgumentException("Invalid time format. Time must be in HH:mm format.");
        }
    }

    /**
     * toString method which returns a string of the entire schedule of cinemaHallMovieEvents
     * @return String which displays all the movie events in the schedule
     */
    @Override
    public String toString() {
        String schedule = "";
        for (CinemaHallMovieEvent event : movieEvents) {
            schedule = schedule + event.toString() + "\n";
        }
        schedule = schedule.trim();
        return schedule;
    }

    /**
     * Method which converts the time to minutes from midnight
     * @param time String which represents time in the HH:MM format
     * @return integer which minutes from midnight
     */

    private int convertToMinutes(String time) {
        String[] timeParts = time.split(":");
        int hours = Integer.parseInt(timeParts[0]);
        int minutes = Integer.parseInt(timeParts[1]);
        return hours * 60 + minutes; // Return the total minutes from 00:00
    }

    /**
     * Method to write the cinemaHallMovieSchedule to a file
     * Writes the movie events closing hours and opening hours
     */

    public synchronized void cinemaHallMovieScheduleWrite() {
        try (FileOutputStream fos = new FileOutputStream("CinemaHallMovieEvents.ser"); //can be any file
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            out.writeObject(this.movieEvents);
            out.writeObject(this.closingHours);
            out.writeObject(this.openingHours);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            //tentative;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method reads the cinemaHallMovie schedule fields from a file. Reads the movie events, movie opening and closing
     * hours. Sets these object parameters to these read in values
     */

    public synchronized void cinemaHallMovieScheduleRead() throws EOFException {

        try (FileInputStream fis = new FileInputStream("CinemaHallMovieEvents.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            this.movieEvents = (ArrayList<CinemaHallMovieEvent>) ois.readObject();
            this.closingHours = (String) ois.readObject();
            this.openingHours = (String) ois.readObject();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (EOFException e) {
            throw new EOFException();
        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    /**
     * Method which writes the entire CinemaHallMovieSchedule to the designated file. It writes the entire object
     */

    public synchronized void writeCinemaHallMovieScheduleToFile() {
        try (FileOutputStream fos = new FileOutputStream("CinemaHallMovieSchedule.ser"); // File to save schedule
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(this); // Write the entire CinemaHallMovieSchedule object to the file
            System.out.println("CinemaHallMovieSchedule object has been serialized and saved to file.");
        } catch (IOException e) {
            e.printStackTrace();
            // Handle file writing errors
        }
    }

    /**
     * Method which reads the entire CinemaHallMovieSchedule from the given file. It reads the entire object that has
     * been written to the file
     */

    public static CinemaHallMovieSchedule readCinemaHallMovieScheduleFromFile() {
        try (FileInputStream fis = new FileInputStream("CinemaHallMovieSchedule.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            CinemaHallMovieSchedule scheduleToReturn = (CinemaHallMovieSchedule) ois.readObject();
            System.out.println("CinemaHallMovieSchedule object has been deserialized and " +
                "loaded from file successfully.");
            return scheduleToReturn;

        } catch (FileNotFoundException e) {
            // Log the exception: file doesn't exist
            System.err.println("Error: CinemaHallMovieSchedule.ser file not found.");
            e.printStackTrace();
        } catch (EOFException e) {
            // Log that the file is empty or malformed
            System.err.println("Reached the end of the file or file is empty.");
            e.printStackTrace();
        } catch (IOException | ClassNotFoundException e) {
            // Handle other errors (e.g., corrupted file or class not found)
            System.err.println("Error reading the CinemaHallMovieSchedule object from the file.");
            e.printStackTrace();
        }
        return null;  // Return null if there's an error reading the file
    }

    /**
     * Method to sort movie events alphabetically by title name and then by date and time
     */

    public void sortMovieEvents() {
        Collections.sort(movieEvents, new Comparator<CinemaHallMovieEvent>() {
            //Collections.sort is a utility method according to javadocumentation that allows you to sort a list based
            // on natural order or custom order with a comparator
            @Override
            // overrides default compare method with a custom one in order to compare alphabetical nd then by time
            public int compare(CinemaHallMovieEvent event1, CinemaHallMovieEvent event2) {
                // First compare by movie name alphabetically
                int movieNameComparison = event1.getMovieName().compareTo(event2.getMovieName());
                if (movieNameComparison != 0) {
                    return movieNameComparison;
                }

                // If movie names are the same, compare by date and start time
                // Parse the date and start time for chronological comparison
                LocalDate date1 = LocalDate.parse(event1.getDate(), DateTimeFormatter.ofPattern("MM-dd-yy"));
                LocalDate date2 = LocalDate.parse(event2.getDate(), DateTimeFormatter.ofPattern("MM-dd-yy"));

                if (!date1.equals(date2)) {
                    return date1.compareTo(date2); // Compare dates
                    // Used from localdate class
                }

                // If dates are the same, compare by start time
                LocalTime startTime1 = LocalTime.parse(event1.getStartTime(), DateTimeFormatter.ofPattern("HH:mm"));
                LocalTime startTime2 = LocalTime.parse(event2.getStartTime(), DateTimeFormatter.ofPattern("HH:mm"));

                return startTime1.compareTo(startTime2); // Compare times
                // Used from local time classes
            }
        });
    }

}