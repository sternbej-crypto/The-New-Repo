import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CS 18000 Group Project -- SeatTestCases class
 *
 * Class which uses JUnit testing for the seat class.
 *
 * This class creates multiple seat objects in order to conduct a comprehensive set of tests on many of the seat methods
 *
 * @author Jacob Young, L27
 *
 * @version November 6, 2025
 *
 */

public class SeatTestCases {
    private Seat seat1;
    private Seat seat2;
    private Seat seat3;
    private Seat seat4;

    @BeforeEach
    public void setup() {
        // Setting up the seat objects before each test
        Seat newSeat1 = new Seat("A", 1, 15, 36);
        Seat newSeat2 = new Seat("D", 4, 4, 2);
        Seat newSeat3 = new Seat();
        Seat newSeat4 = new Seat("A", 1, 15, 36);
        this.seat1 = newSeat1;
        this.seat2 = newSeat2;
        this.seat3 = newSeat3;
        this.seat4 = newSeat4;
    }

    @Test
    public void testSeatNumber() {
        // Test to ensure that seat numbers are the same as they were initally constructed
        assertEquals(seat1.getSeatNumber(), 15);
        assertEquals(seat2.getSeatNumber(), 4);
        assertEquals(seat3.getSeatNumber(), -1);
        // Should return -1 since it is an invalid seat
    }

    @Test
    public void testIsAvailable() {
        // Test to ensure that the seats are available by default
        // Sets seat 2 availability to false with the set function and then checks that availability was set to false
        assertEquals(seat1.isAvailable(), true);
        assertEquals(seat2.isAvailable(), true);
        seat2.setAvailability(false);
        assertEquals(seat2.isAvailable(), false);
    }

    @Test
    public void isSeatEqual() {
        // Test to ensure that the isSeatEqual method is working
        // Seat 1 and seat 4 are the same seat while seat 2 and seat 4 are not
        assertEquals(seat1.isSeatEqual(seat4), true);
        assertEquals(seat2.isSeatEqual(seat4), false);
    }

}
