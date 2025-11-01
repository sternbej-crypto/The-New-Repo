import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CinemaHallReservationsTestCases {
    private CinemaHallReservations cinemaHallReservations;

    @BeforeEach
    public void setUp() {
        cinemaHallReservations = new CinemaHallReservations(12, 30, 20);
    }

    @Test
    public void bookSeatsTest() {
        assertTrue(cinemaHallReservations.bookSeats("A", 5), "Should Book Seats A5 successfully");
        assertEquals(cinemaHallReservations.getTotalSeats() - 1, cinemaHallReservations.getAvailableSeats(),
                "Should have 599 seats left");

    }

    @Test
    public void cancelSeatsTest() {
        cinemaHallReservations.bookSeats("A", 5);

        assertTrue(cinemaHallReservations.cancelBooking("A", 5),
                "Should Cancel Seats A5 successfully");

        assertEquals(cinemaHallReservations.getTotalSeats(), cinemaHallReservations.getAvailableSeats(),
                "Should have 600 seats left");
    }

    @Test
    public void bookSeatsTestFail() {
        cinemaHallReservations.bookSeats("A", 5);
        assertFalse(cinemaHallReservations.bookSeats("A", 5), "Should not Book Seats A5 successfully");
    }

    @Test
    public void cancelSeatsTestFail() {
        assertFalse(cinemaHallReservations.cancelBooking("A", 5), "Should not Cancel Seats A5 successfully");
    }

    @Test
    public void isSeatAvailableTest() {
        assertTrue(cinemaHallReservations.isSeatAvailable("A", 5), "Seat should be available");
    }

}
