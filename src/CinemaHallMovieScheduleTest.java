import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.*;

/**
 * CS 18000 Group Project -- CinemaHallMovieScheduleTest class
 *
 * Class which uses JUnit testing for the CinemaHallMovieSchedule class.
 *
 * This class creates multiple seat objects in order to conduct a comprehensive set of tests on many of the
 * CinemaHallMovieSchedule methods
 *
 * @author Jacob Young, L27
 *
 * @version November 6, 2025
 *
 */

public class CinemaHallMovieScheduleTest {
    // Fields for three CinemaHall Objects
    private CinemaHall cinemaHall1;
    private CinemaHall cinemaHall2;
    private CinemaHall cinemaHall3;

    // Fields for the five cinemaHall objects
    private CinemaHallMovieEvent cinemaHallMovieEvent;
    private CinemaHallMovieEvent cinemaHallMovieEvent2;
    private CinemaHallMovieEvent cinemaHallMovieEvent3;
    private CinemaHallMovieEvent cinemaHallMovieEvent4;
    private CinemaHallMovieEvent cinemaHallMovieEvent5;

    // ArrayList which holds cinemaHallMovieVetns
    private ArrayList<CinemaHallMovieEvent> cinemaHallMovieEvents;

    // Cinema Hall Movie Schedule
    private CinemaHallMovieSchedule cinemaHallMovieSchedule;

    private static final String SCHEDULE_FILE = "CinemaHallMovieSchedule.ser";
    private static final String EVENT_FILE = "CinemaHallMovieEvent.ser";

    @AfterEach

    public void cleanUp() {
        File file = new File(SCHEDULE_FILE);
        File file2 = new File(EVENT_FILE);
        if (file.exists()) {
            file.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
    }


    @BeforeEach
    public void setUp() {
        cinemaHall1 = new CinemaHall(1, 12, 5);
        cinemaHall2 = new CinemaHall(2, 12, 5);
        cinemaHall3 = new CinemaHall(3, 12, 5);

        cinemaHallMovieEvent = new CinemaHallMovieEvent(cinemaHall1, 75, "15:45", "10-25-25",
                "Superman", 12.50);
        cinemaHallMovieEvent2 = new CinemaHallMovieEvent(cinemaHall2, 100, "13:45",
                "10-25-25", "Fallen Empire", 12.75);
        cinemaHallMovieEvent3 = new CinemaHallMovieEvent(cinemaHall3, 75, "8:45", "10-24-25",
                "Superman", 12.50);
        cinemaHallMovieEvent4 = new CinemaHallMovieEvent(cinemaHall1, 86, "8:45", "10-24-25",
                "Once More", 11.50);
        cinemaHallMovieEvent5 = new CinemaHallMovieEvent(cinemaHall2, 75, "18:45", "10-25-25",
                "Jade's Minion Memes ", 13.99);

        cinemaHallMovieEvents = new ArrayList();
        File movieTestFile = new File("MovieTest.txt");


        cinemaHallMovieSchedule = new CinemaHallMovieSchedule(cinemaHallMovieEvents, movieTestFile, "8:00",
                "11:00");
        cinemaHallMovieSchedule.addMovieEvent(cinemaHallMovieEvent);
        cinemaHallMovieSchedule.addMovieEvent(cinemaHallMovieEvent2);
        cinemaHallMovieSchedule.addMovieEvent(cinemaHallMovieEvent3);
        cinemaHallMovieSchedule.addMovieEvent(cinemaHallMovieEvent4);
        cinemaHallMovieSchedule.addMovieEvent(cinemaHallMovieEvent5);
    }

    @Test
    public void testCinemaHallMovieSchedule() {
        CinemaHallMovieEvent test1 = cinemaHallMovieSchedule.findCinemaHallMovieEvent("Superman", "10-"
                        + "25-25",
                "15:45", 1);
        CinemaHallMovieEvent test2 = cinemaHallMovieSchedule.findCinemaHallMovieEvent("Fallen Empire",
                "10-25-25", "13:45", 2);
        assertEquals(cinemaHallMovieEvent, test1, "This Event should equal the test case event!");
        assertEquals(cinemaHallMovieEvent2, test2, "This Event should equal the test case event!");
    }

    @Test
    void testFindCinemaHallMovieEventFail1() {
        assertThrows(CinemaHallEventNotFoundException.class, () -> cinemaHallMovieSchedule
                        .findCinemaHallMovieEvent("Jade's Memes", "NOT A REAL DATE",
                                "NOT A REAL TIME", 3),
                "Make sure that CinemaHallMovieEvent is " +
                        "throwing the right Exception(CinemaHallEventNotFoundException)!");
    }

    @Test
    void testSetHours() {
        // Test to ensure the method sets the hours for valid hour inputs
        cinemaHallMovieSchedule.setOpeningHours("10:00");
        assertEquals("10:00", cinemaHallMovieSchedule.getOpeningHours(), "Opening hours " +
                "should equal the test case event(10:00)!");
        cinemaHallMovieSchedule.setClosingHours("21:00");
        assertEquals("21:00", cinemaHallMovieSchedule.getClosingHours(), "Closing hours should equal "
                + "21:00!");

    }

    @Test
    void testSetHoursFail() {
        // Series of tests to ensure that the cinemaHallMovieSchedule throws the correct errors for non functional
        // hours
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setOpeningHours("25:00"),
                "Opening hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setClosingHours("25:00"),
                "Closing hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setOpeningHours("21:93"),
                "Opening hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setClosingHours("18:61"),
                "Closing hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setOpeningHours("NOT A REAL TIME"),
                "Opening hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setClosingHours("FAKE"),
                "Closing hours should throw IllegalArgumentException!");
        assertThrows(IllegalArgumentException.class, ()-> cinemaHallMovieSchedule.setClosingHours("1:00"),
                "Closing hours should throw IllegalArgumentException as it is before opening hours!");

    }

    @Test
    void testCinemaHallMovieScheduleSerialization() throws IOException {
        // Test file for serialization
        File testFile = new File("CinemaHallMovieEventsTest.ser");

        // Create a schedule to write to file
        CinemaHallMovieSchedule scheduleToWrite = new CinemaHallMovieSchedule(
                cinemaHallMovieEvents,
                testFile,
                "08:00",
                "23:00"
        );

        // Write to file
        scheduleToWrite.cinemaHallMovieScheduleWrite();

        // Create a new empty schedule to load from file
        CinemaHallMovieSchedule scheduleToRead = new CinemaHallMovieSchedule(testFile, "08:00",
                "23:00");

        // Read from file
        scheduleToRead.cinemaHallMovieScheduleRead();

        // Verify movie events were properly read back
        assertEquals(cinemaHallMovieEvents.size(), scheduleToRead.getMovieEvents().size(),
                "Movie events list size should match after reading from file!");

        // Verify opening and closing hours were correctly restored
        assertEquals("08:00", scheduleToRead.getOpeningHours(),
                "Opening hours should match the value written to file!");
        assertEquals("23:00", scheduleToRead.getClosingHours(),
                "Closing hours should match the value written to file!");

        // Check that one specific event matches by name/date/time
        CinemaHallMovieEvent eventWritten = cinemaHallMovieEvents.get(0);
        CinemaHallMovieEvent eventRead = scheduleToRead.getMovieEvents().get(0);
        assertEquals(eventWritten.getMovieName(), eventRead.getMovieName(),
                "Movie names should match after serialization/deserialization!");

        // Cleanup file after test
        if (testFile.exists()) {
            testFile.delete();
            // deletes the file
        }
    }

    @Test
    void cinemaHallMovieScheduleSerializationTest() {
        cinemaHallMovieSchedule.writeCinemaHallMovieScheduleToFile();

        CinemaHallMovieSchedule scheduleToRead = CinemaHallMovieSchedule.readCinemaHallMovieScheduleFromFile();

        CinemaHallMovieEvent test1 = scheduleToRead.findCinemaHallMovieEvent("Superman", "10-"
                        + "25-25",
                "15:45", 1);
        assertEquals(test1.getMovieName(), "Superman");

        System.out.println(scheduleToRead.toString());


    }





}
