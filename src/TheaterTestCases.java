import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

/**
 * CS 18000 Group Project -- Theater Test class
 *
 * Test cases to check various methods in Theater.java
 *
 * @author Jacob Young, L27
 *
 * @version November 8, 2025
 *
 */

public class TheaterTestCases {

    Theater theaterTest;
    CinemaHall cinemaHall1;
    CinemaHall cinemaHall2;

    @BeforeEach
    public void setUp() {
         this.theaterTest = new Theater("AMC");
         this.cinemaHall1 = new CinemaHall(1, 30, 20);
         this.cinemaHall2 = new CinemaHall(2, 16, 25);
    }

    @Test
    public void testTheaterRoomAddAndRemove() {
        // Test to ensure that the methods to add and remove CinemaHalls is functioning as intended
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        assertEquals(2, theaterTest.getCinemaHalls().size(), "Expected Length of the Theater to be " +
                "two for its CinemaHall Array!");
        theaterTest.removeCinemaHall(1);
        assertEquals(1, theaterTest.getCinemaHalls().size(),"Epected length of the theater to be" +
                "one for its CinemaHall Array!");
        theaterTest.addCinemaHall(cinemaHall1);
    }

    @Test
    public void findTheaterRoomTest() {
        // Test to ensure that the find CinemaHall method returns the right cinemaHall object
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        CinemaHall hall1 = theaterTest.findCinemaHall(1);

        assertEquals(600, hall1.getTotalSeats(), "Should grab CinemaHall 1 which has 600 seats!");

    }

    @Test
    public void findTheaterRoomTest2() {
        assertThrows(CinemaHallNotFound.class, ()-> theaterTest.findCinemaHall(3),
                "Should throw CinemaHallNotFound Exception!!");
    }

}
