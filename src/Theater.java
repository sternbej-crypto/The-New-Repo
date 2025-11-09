import java.util.*;

/**
 * CS 18000 Group Project -- Theater Class
 *
 * The Theater class represents an entire theater, made of its CinemaHalls
 *
 * The class which implements a basic constructor and methods to handle the objects in the array in order
 * to handle/manipulate the CinemahHall objects in the array.
 *
 * @author Jacob Young, L27
 *
 * @version November 2, 2025
 *
 */

public class Theater implements TheaterInterface {
    private ArrayList<CinemaHall> cinemaHalls;

    /**
     * Basic constructor which initializes the theater object and its field
     */
    public Theater() {
        cinemaHalls = new ArrayList<>();
    }

    /**
     * Adds the CinemaHall object into the array storing the CinemaHallObjects
     * @param cinemaHall CinemaHall object to add in the array
     **/

    @Override
    public void addCinemaHall(CinemaHall cinemaHall) {
        cinemaHalls.add(cinemaHall);
    }

    /**
     * Simple method which finds the CinemaHall with the given integer which should represent the theater number to find
     * @param theaterNumber Theater number to search for
     * @return CinemaHall which with the inputted number(if found)
     */

    public CinemaHall findCinemaHall(int theaterNumber) throws CinemaHallNotFound {
        for (CinemaHall cinemaHall : cinemaHalls) {
            if (cinemaHall.getTheaterRoomNumber() == theaterNumber) {
                return cinemaHall;
            }
        }
        throw new CinemaHallNotFound("Cinema hall not found with theater number: " + theaterNumber);
    }


    /**
     * Method which removes the specified CinemaHall based on its TheaterNumber
     * @param theaterNumber Theater Number to remove
     * @throws CinemaHallNotFound Error if the given CinemaHall does not found.
     */

    public void removeCinemaHall(int theaterNumber) throws CinemaHallNotFound {
        Iterator<CinemaHall> iterator = cinemaHalls.iterator();
        while (iterator.hasNext()) {
            CinemaHall cinemaHall = iterator.next();
            if (cinemaHall.getTheaterRoomNumber() == theaterNumber) {
                iterator.remove();
                return; // Exit once the cinema hall is removed
            }
        }
        throw new CinemaHallNotFound("Cinema hall not found");
    }


    /**
     * Simple getter method which returns the entire list of the CinemaHalls which represents the theater
     * @return List<CinemaHall> represents all the theaters in the CinemaHalls
     */


    public List<CinemaHall> getCinemaHalls() {
        return cinemaHalls;
    }

}
