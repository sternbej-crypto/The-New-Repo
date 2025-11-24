import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CS 18000 Group Project -- Theater Test class
 *
 * Test cases to check various methods in Theater.java
 *
 * @author Jacob Young, Juwon Adeyiolu L27
 * @version November 8, 2025
 *
 */

public class TheaterTestCases {

    Theater theaterTest;
    CinemaHall cinemaHall1;
    CinemaHall cinemaHall2;
    private static final String CINEMA_FILE = "CinemaHallObjects.ser";
    private static final String THEATER_FILE = "TheaterObject.ser";

    @AfterEach
    public void cleanUp() {
        File file = new File(THEATER_FILE);
        File file2 = new File(CINEMA_FILE);
        if (file.exists()) {
            file.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
    }


    @BeforeEach
    public void setUp() {
        this.theaterTest = new Theater("AMC");
        this.cinemaHall1 = new CinemaHall(1, 30, 20);
        this.cinemaHall2 = new CinemaHall(2, 16, 25);
    }

    /**
     * Checks if we can add halls to the list and remove them properly.
     */
    @Test
    public void testTheaterRoomAddAndRemove() {
        // Test to ensure that the methods to add and remove CinemaHalls is functioning as intended
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        assertEquals(2, theaterTest.getCinemaHalls().size(), "Expected Length of the Theater to be " +
                "two for its CinemaHall Array!");
        theaterTest.removeCinemaHall(1);
        assertEquals(1, theaterTest.getCinemaHalls().size(), "Epected length of the theater to be" +
                "one for its CinemaHall Array!");
        theaterTest.addCinemaHall(cinemaHall1);
    }

    /**
     * Ensures findCinemaHall() grabs the correct hall based on its room number.
     */
    @Test
    public void findTheaterRoomTest() {
        // Test to ensure that the find CinemaHall method returns the right cinemaHall object
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        CinemaHall hall1 = theaterTest.findCinemaHall(1);

        assertEquals(600, hall1.getTotalSeats(), "Should grab CinemaHall 1 which has 600 seats!");

    }

    /**
     * Confirms that looking for a missing hall throws the expected exception.
     */
    @Test
    public void findTheaterRoomTest2() {
        assertThrows(CinemaHallNotFoundException.class, ()-> theaterTest.findCinemaHall(3),
                "Should throw CinemaHallNotFound Exception!!");
    }

    /**
     * Makes sure cinemaHallWrite() actually creates the "CinemaHallObjects.ser" file.
     */
    @Test
    public void testCinemaHallWriteCreatesFile() {
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.cinemaHallWrite();
        File cinemaFile = new File(CINEMA_FILE);
        assertTrue(cinemaFile.exists(), "The CinemaHallObjects.ser file should exist after calling cinemaHallWrite.");
        assertTrue(cinemaFile.length() > 0, "The serialization file should not be empty.");
    }

    /**
     * Tests if cinemaHallGet() can load a hall and confirm its data (like seat count) is correct.
     */
    @Test
    public void testCinemaHallGetRetrievesSavedObject() {
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        theaterTest.cinemaHallWrite();

        CinemaHall cinemaHall = new CinemaHall(2, 1, 1);

        try {
            CinemaHall loadedHall = theaterTest.cinemaHallGet(cinemaHall);

            assertNotNull(loadedHall, "The loaded hall should not be null.");
            assertEquals(2, loadedHall.getTheaterRoomNumber(), "The loaded hall should be Room 2.");
            assertEquals(400, loadedHall.getTotalSeats(), "The seat count of the loaded Hall 2 " +
                    "should match the saved count.");

        } catch (CinemaHallNotFoundException e) {
            fail("cinemaHallGet should not throw an exception when the object is present in the file.");
        }
    }

    /**
     * Checks that cinemaHallGet() throws the right exception when we ask for a hall that wasn't saved.
     */
    @Test
    public void testCinemaHallGetThrowsExceptionForMissingObject() {
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.cinemaHallWrite();

        CinemaHall missingHall = new CinemaHall(3, 1, 1);
        assertThrows(CinemaHallNotFoundException.class,
            () -> theaterTest.cinemaHallGet(missingHall),
                "cinemaHallGet should throw CinemaHallNotFoundException for a hall not in the file.");
    }

    @Test
    public void testWriteAndReadTheaterObject() {
        theaterTest.addCinemaHall(cinemaHall1);
        theaterTest.addCinemaHall(cinemaHall2);
        theaterTest.writeTheaterToFile();
        Theater theaterReadTest = Theater.readTheaterFromFile();
        CinemaHall testingCinemaHall = theaterReadTest.findCinemaHall(1);
        assertTrue(testingCinemaHall.getTheaterRoomNumber() == 1, "The cinema hall should be Room 1.");


    }
}