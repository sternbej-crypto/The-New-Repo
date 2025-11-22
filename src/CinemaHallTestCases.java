import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CS 18000 Group Project -- CinemaHallTest class
 *
 * CinemaHallTestClass uses JUnit testing for the CinemaHallTest class
 *
 * This class uses Junit testing in order to conduct a comprehensive test on the methods within the CinemaHall object
 *
 * @author Jacob Young, L27
 *
 * @version November 6, 2025
 *
 */

public class CinemaHallTestCases {

    private CinemaHall hall;

    @BeforeEach
    public void setUp() {
        // Set up a CinemaHall instance before each test
        hall = new CinemaHall(12, 30, 20);
        // Assuming a hall is theater 12, has 30 rows, 20 seats per row
    }

    @Test
    public void testGetSeatStringValidSeat() {
        // Test for a valid seat in a section
        String seatString = hall.getSeatString("AC", 15);
        assertNotNull(seatString);  // Assuming this will return a valid seat string
        assertTrue(seatString.contains("AC"), "Expected seat string to contain 'AC'");
    }


    @Test
    public void testGetSeatStringSeatNotFound() {
        // Test getting a seat that doesn't exist
        String seatString = hall.getSeatString("AF", 1);
        assertEquals("Error: Row 'AF' does not exist in this cinema hall.", seatString, "Expected 'Seat Not Found.' " +
                "when seat doesn't exist");
    }

    @Test
    public void testGetTotalSeats() {

        assertEquals(600, hall.getTotalSeats(), "Expected total seats to be 600 in a theater" +
                " which has 30 rows and 20 seats per row.");
    }
}
    

