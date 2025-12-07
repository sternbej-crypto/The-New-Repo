import java.util.*;
import java.io.*;

/**
 * CS 18000 Group Project -- Theater Class
 * <p>
 * The Theater class represents an entire theater, made of its CinemaHalls
 * <p>
 * The class which implements a basic constructor and methods to handle the objects in the array in order
 * to handle/manipulate the Cinema Hall objects in the array.
 *
 * @author Jacob Young and Matthew Titzer, L27
 * @version November 2, 2025
 *
 */

public class Theater implements TheaterInterface, Serializable {
    private ArrayList<CinemaHall> cinemaHalls;
    private String theaterName;

    /**
     * Basic constructor which initializes the theater object and its field
     */
    public Theater(String theaterName) {
        cinemaHalls = new ArrayList<>();
        this.theaterName = theaterName;
    }

    /**
     * Adds the CinemaHall object into the array storing the CinemaHallObjects
     *
     * @param cinemaHall CinemaHall object to add in the array
     **/

    @Override
    public void addCinemaHall(CinemaHall cinemaHall) {
        cinemaHalls.add(cinemaHall);
    }

    /**
     * Simple method which finds the CinemaHall with the given integer which should represent the theater number to find
     *
     * @param theaterNumber Theater number to search for
     * @return CinemaHall which with the inputted number(if found)
     */

    public CinemaHall findCinemaHall(int theaterNumber) throws CinemaHallNotFoundException {
        for (CinemaHall cinemaHall : cinemaHalls) {
            if (cinemaHall.getTheaterRoomNumber() == theaterNumber) {
                return cinemaHall;
            }
        }
        throw new CinemaHallNotFoundException("Cinema hall not found with theater number: " + theaterNumber);
    }


    /**
     * Method which removes the specified CinemaHall based on its TheaterNumber
     *
     * @param theaterNumber Theater Number to remove
     * @throws CinemaHallNotFoundException Error if the given CinemaHall does not found.
     */

    public void removeCinemaHall(int theaterNumber) throws CinemaHallNotFoundException {
        Iterator<CinemaHall> iterator = cinemaHalls.iterator();
        while (iterator.hasNext()) {
            CinemaHall cinemaHall = iterator.next();
            if (cinemaHall.getTheaterRoomNumber() == theaterNumber) {
                iterator.remove();
                return; // Exit once the cinema hall is removed
            }
        }
        throw new CinemaHallNotFoundException("Cinema hall not found");
    }


    /**
     * Simple getter method which returns the entire list of the CinemaHalls which represents the theater
     *
     * @return List<CinemaHall> represents all the theaters in the CinemaHalls
     */


    public List<CinemaHall> getCinemaHalls() {
        return cinemaHalls;
    }

    /**
     * Simple getter method to get the theaterName
     *
     * @return String which is the TheaterName
     */
    public String getTheaterName() {
        return theaterName;
    }

    /**
     * Simple setter method which sets the theaterName
     *
     * @param theaterName String to represent the TheaterName
     */
    public void setTheaterName(String theaterName) {
        this.theaterName = theaterName;
    }


    /**
     * Method that writes the list
     * of cinemaHalls in the theater to the CinemaHallObjects.ser
     * file to save them for later use/reference
     */

    public void cinemaHallWrite() {
        try (FileOutputStream fos = new FileOutputStream("CinemaHallObjects.ser"); //can be any file
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            out.writeObject(this.cinemaHalls);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            //tentative;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method that retrieves the CinemaHall object that
     * is specified in the parameter from the CinemaHallObjects.ser file.
     * If the CinemaHall doesn't exist in the file, it throws an exception.
     *
     * @param myHall
     * @return CinemaHall object
     */

    public CinemaHall cinemaHallGet(CinemaHall myHall) {
        CinemaHall myHallToReturn;
        try (FileInputStream fis = new FileInputStream("CinemaHallObjects.ser");
             ObjectInputStream ois = new ObjectInputStream(fis);) {
            List<CinemaHall> hall = (List<CinemaHall>) ois.readObject();
            if (hall.size() == 0) {
                return null;
            }
            boolean foundHall = false;
            for (int i = 0; i < hall.size(); i++) {
                if (myHall.checkIfSameCinemaHall(hall.get(i))) {
                    myHallToReturn = hall.get(i);
                    foundHall = true;
                    return myHallToReturn;
                }
            }
            throw new CinemaHallNotFoundException("Error: Cinema Hall Not Found");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new CinemaHallNotFoundException("Error: Cinema Hall Not Found");
        } catch (Exception e) {
            e.printStackTrace();
            throw new CinemaHallNotFoundException("Error: Cinema Hall Not Found");
        }
    }

    /**
     * Writes the Theater object to TheaterObjects.ser file
     */
    public void writeTheaterToFile() {
        try (FileOutputStream fos = new FileOutputStream("TheaterObjects.ser");
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            out.writeObject(this);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Reads Theater object from TheaterObjects.ser file
     *
     * @return Theater object from file, or null if error occurs
     */
    public static Theater readTheaterFromFile() {
        try (FileInputStream fis = new FileInputStream("TheaterObjects.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Theater) ois.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("Warning: First-Time Setup has not been run. Login to the Admin menu to perform FTS.");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}