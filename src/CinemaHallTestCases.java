import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CinemaHallTestCases {

    private CinemaHall hall;

    @BeforeEach
    public void setUp() {
        // Set up a CinemaHall instance before each test
        hall = new CinemaHall(12, 30, 20);  // Assuming a hall is theater 12, has 30 rows, 20 seats per row
    }

    @Test
    public void testGetSeatString_ValidSeat() {
        // Test for a valid seat in a section
        String seatString = hall.getSeatString("AC", 15);
        assertNotNull(seatString);  // Assuming this will return a valid seat string
        assertTrue(seatString.contains("AC"), "Expected seat string to contain 'AC'");
    }

    @Test
    public void testBookSeats_ValidBooking() {
        // Test for booking seats successfully
        boolean booking = hall.bookSeats("AD", 10);
        assertTrue(booking, "Expected booking to be successful");
    }

    @Test
    public void testBookSeats_AlreadyBooked() {
        // Try booking the same seats again, expecting failure
        hall.bookSeats("AD", 10);  // First booking
        boolean booking = hall.bookSeats("AD", 10);  // Second booking attempt
        assertFalse(booking, "Expected booking to fail as seats are already booked");
    }

    @Test
    public void testCancelBooking_ValidCancellation() {
        // Test canceling a booking
        hall.bookSeats("AD", 10);  // First book the seats
        boolean cancel = hall.cancelBooking("AD", 10);  // Then cancel it
        assertTrue(cancel, "Expected cancellation to be successful");
    }

    @Test
    public void testCancelBooking_NotBooked() {
        // Test canceling when no seats are booked
        boolean cancel = hall.cancelBooking("AD", 10);
        assertFalse(cancel, "Expected cancellation to fail as no seats were booked");
    }

    @Test
    public void testGetSeatString_SeatNotFound() {
        // Test getting a seat that doesn't exist
        String seatString = hall.getSeatString("AF", 1);
        assertEquals("Seat Not Found.", seatString, "Expected 'Seat Not Found.' when seat doesn't exist");
    }
}
    
}
