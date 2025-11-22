import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CS 18000 Group Project -- CinemaHallReservationsTest class
 *
 * Class which uses JUnit testing for the CinemaHallReservations class.
 *
 * This class creates multiple seat objects in order to conduct a comprehensive set of tests on many of the
 * CinemaHallReservations methods
 *
 * @author Jacob Young, L27
 *
 * @version November 6, 2025
 *
 */

public class CinemaHallReservationsTestCases {
    private CinemaHallReservations cinemaHallReservations;

    @BeforeEach
    public void setUp() {
        
        cinemaHallReservations = new CinemaHallReservations(12, 30, 20);
    }

    @Test
    public void bookSeatsTest() throws SeatUnavailableException, SeatNotFoundException {
        cinemaHallReservations.bookSeats("B", 6);
        assertEquals(cinemaHallReservations.getTotalSeats() - 1, cinemaHallReservations.getAvailableSeats(),
                "Should have 599 seats left");
        cinemaHallReservations.displaySeatingChart();

    }

    @Test
    public void cancelSeatsTest() throws SeatUnavailableException, SeatNotFoundException {
        cinemaHallReservations.bookSeats("A", 5);

        cinemaHallReservations.cancelBooking("A", 5);

        assertEquals(cinemaHallReservations.getTotalSeats(), cinemaHallReservations.getAvailableSeats(),
                "Should have 600 seats left");
    }

    @Test
    public void bookSeatsTestFail() throws SeatUnavailableException, SeatNotFoundException {
        cinemaHallReservations.bookSeats("A", 5);
        assertThrows(SeatUnavailableException.class, () -> cinemaHallReservations.bookSeats("A", 5),
                "Should throw SeatUnavailableException when trying to rebook an already booked seat.");
    }

    @Test
    public void cancelSeatsTestFail() {
        assertThrows(SeatUnavailableException.class, () -> cinemaHallReservations.cancelBooking("A", 5));
    }

    @Test
    public void isSeatAvailableTest() throws SeatNotFoundException {
        assertTrue(cinemaHallReservations.isSeatAvailable("A", 5), "Seat should be available");
    }

    @Test
    public void seatDoesntExistTest() {
        assertThrows(SeatNotFoundException.class, () -> cinemaHallReservations.bookSeats("AZ", 5));
    }

    @Test
    public void seatDoesntExistsTestFail() {
        assertThrows(SeatNotFoundException.class, () -> cinemaHallReservations.isSeatAvailable("AZ", 5));
    }




}
