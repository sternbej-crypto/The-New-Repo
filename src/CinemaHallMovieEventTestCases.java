import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CS 18000 Group Project -- CinemaHallMovieEventTestCases class
 *
 * Class which uses JUnit testing for the CinemaHallMovieEvent class.
 *
 * This class creates multiple seat objects in order to conduct a comprehensive set of tests on many of the
 * CinemaHallMovieEvent methods
 *
 * @author Jacob Young & Jade Driscoll, L27
 *
 * @version November 6, 2025
 *
 */

public class CinemaHallMovieEventTestCases {


    private CinemaHallMovieEvent cinemaHallMovieEvent;
    private CinemaHall cinemaHall;

    @BeforeEach
    public void setUp() {
        cinemaHall = new CinemaHall(5, 12, 5);
        cinemaHallMovieEvent = new CinemaHallMovieEvent(cinemaHall, 75, "15:45", "10-25-25",
                "Superman", 12.50);
    }

    @Test
    public void testGetMovieLength() {
        // Test ensures that the Movie Length fields was instantiated correctly
        assertEquals(75, cinemaHallMovieEvent.getMovieLength(), "Movie length is not equal to 75.");
    }

    @Test
    public void testGetStartTime() {
        // Test ensures that the start time field was instantiated correctly
        assertEquals("15:45", cinemaHallMovieEvent.getStartTime(), "Movie start time is not equal" +
                " to 15:45.");
    }

    @Test
    public void testResevationMethodFail() throws SeatUnavailableException, SeatNotFoundException {
        // test ensures that the cinemaHallMovie throws the SeatUnavailable error assuming that the seat was already
        // reserved
        cinemaHallMovieEvent.seatReserver("C", 4);
        assertThrows(SeatUnavailableException.class, () -> cinemaHallMovieEvent.seatReserver
                        ("C", 4)
                , "Method should throw SeatUnavailableException");
    }


    @Test
    public void testReservationMethodSuccess() throws SeatUnavailableException, SeatNotFoundException {
        // Test to ensure reservations fo valid seats is successful and that available seats decreases properly
        // Ensure the seat is available before booking
        Seat seatToCompare = cinemaHall.getSeat("C", 4);
        seatToCompare.setAvailability(false); // make sure seat is available

        // Reserve the seat
        Seat reservedSeat = cinemaHallMovieEvent.seatReserver("C", 4);


        CinemaHallReservations reservationsTheater =  cinemaHallMovieEvent.getCinemaHallReservations();
        assertTrue(reservedSeat.isSeatEqual(seatToCompare), "reserved Seat should be the same as the one" +
                "in the cinemaHall object");
        assertEquals(59, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 59.");

        Seat reservedSeat2 = cinemaHallMovieEvent.seatReserver("D", 4);

        assertEquals(58, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 58.(Second seat was reserved)");
    }

    @Test
    public void testResevationMethodFail2() throws SeatUnavailableException, SeatNotFoundException {
        // Test to ensure that errors are thrown when invalid seats are given as parameters(SeatNotFoundException)
        assertThrows(SeatNotFoundException.class, () -> cinemaHallMovieEvent.seatReserver("Z", 4));
        assertEquals(60, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 60.");
    }

    @Test
    public void testResevationMethodFail3() throws SeatUnavailableException, SeatNotFoundException {
        // Test to ensure that errors are thrown when invalid seats are given as parameters(SeatNotFoundException)
        assertThrows(SeatNotFoundException.class, () -> cinemaHallMovieEvent.seatReserver("A", 6));
        assertEquals(60, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 60.");
    }

    @Test
    public void testResevationMethodFail4() throws SeatUnavailableException, SeatNotFoundException {
        assertThrows(SeatNotFoundException.class, () -> cinemaHallMovieEvent.seatReserver("AB", 6));

    }

    @Test
    public void testSeatCancellationSuccess() throws SeatUnavailableException, SeatNotFoundException {
        // Test to ensure that seat cancellation works properly
        cinemaHallMovieEvent.seatReserver("B", 3);
        assertEquals(59, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 59.");

        System.out.println(cinemaHallMovieEvent.toString());

        cinemaHallMovieEvent.seatCancellation("B", 3);
        assertEquals(60, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal to"
                +
                " 60.(After cancellation)");

        System.out.println(cinemaHallMovieEvent.toString());
    }

    @Test
    public void testSeatCancellationFail() throws SeatUnavailableException, SeatNotFoundException {
        // Test to ensure that seat cancellation throws the SeatNotFoundException when invalid seats are given
        assertThrows(SeatNotFoundException.class, () -> cinemaHallMovieEvent.seatCancellation("Z", 3));
    }

    @Test
    public void testSeatLock() throws SeatUnavailableException, SeatNotFoundException {

        CinemaHallReservations theaterTest = cinemaHallMovieEvent.getCinemaHallResevations();
        cinemaHallMovieEvent.seatLock("C", 4);

        Seat seat = theaterTest.getSeat("C", 4);
        assertTrue(seat.isLockedOut(), "Seat should be locked out!");
        theaterTest.displaySeatingChart();
        assertEquals(59, theaterTest.getAvailableSeats(), "Unbooked Seats should be equal to 59");
    }

    @Test
    public void testSeatLockFail1() throws SeatUnavailableException, SeatNotFoundException {
        assertThrows(SeatNotFoundException.class, () -> cinemaHallMovieEvent.seatLock("Z", 4));
    }

    @Test
    public void testBookOnLockedSeat() throws SeatUnavailableException, SeatNotFoundException {
        cinemaHallMovieEvent.seatLock("B", 4);

        cinemaHallMovieEvent.seatLock("C", 4);

        cinemaHallMovieEvent.seatReserver("B", 5);

        System.out.println(cinemaHallMovieEvent.toString());

        CinemaHallReservations theaterTest = cinemaHallMovieEvent.getCinemaHallResevations();
        theaterTest.displaySeatingChart();

        assertEquals(57, cinemaHallMovieEvent.getAvailableSeats(), "Unbooked Seats should be equal " +
                "to 57");


        assertThrows(SeatUnavailableException.class, () -> cinemaHallMovieEvent.seatReserver("C", 4));
    }

    @Test
    public void testMassBook() throws SeatUnavailableException, SeatNotFoundException {
        // Test if the mass book works successfully
        cinemaHallMovieEvent.massBookMethod(20);
        cinemaHallMovieEvent.getCinemaHallResevations().displaySeatingChart();
        assertEquals(40, cinemaHallMovieEvent.getAvailableSeats(),
                "Unbooked Seats should be equal to 40.");

    }

    @Test
    public void testMassBookFail() throws SeatUnavailableException, SeatNotFoundException {
        // Test where the mass book fails when the number of seats to reserve is great than one
        assertThrows(SeatUnavailableException.class, () -> cinemaHallMovieEvent.massBookMethod(69));
    }


    @Test
    public void testMassBookFail2() throws SeatUnavailableException, SeatNotFoundException {
        // Test where the mass book fails since the amount of seats available is less than what the user requested
        cinemaHallMovieEvent.seatLock("B", 4);
        cinemaHallMovieEvent.seatLock("C", 4);
        cinemaHallMovieEvent.seatLock("B", 2);
        cinemaHallMovieEvent.seatLock("C", 1);
        assertThrows(SeatUnavailableException.class, () -> cinemaHallMovieEvent.massBookMethod(57));
    }

    @Test
    public void testMassBook2() throws SeatUnavailableException, SeatNotFoundException {
        cinemaHallMovieEvent.seatLock("B", 4);
        cinemaHallMovieEvent.seatLock("C", 4);
        cinemaHallMovieEvent.seatLock("B", 2);
        cinemaHallMovieEvent.massBookMethod(27);
        assertEquals(30, cinemaHallMovieEvent.getAvailableSeats(),
                "Unbooked Seats should be equal to 30");
        cinemaHallMovieEvent.getCinemaHallResevations().displaySeatingChart();

    }

    @Test
    public void testDynamicPricing() {
        CinemaHall dateHall = new CinemaHall(9, 10, 10);
        CinemaHallMovieEvent dateEvent = new CinemaHallMovieEvent(dateHall, 120, "20:00",
                "12/15/2025", "A Minecraft Movie", 1.00);
        dateEvent.updatePrice();
        assertEquals(0.95, dateEvent.getCurrentTicketPrice(), "Price should be 0.95 but is " +
                dateEvent.getCurrentTicketPrice());
        CinemaHallMovieEvent dateEvent2 = new CinemaHallMovieEvent(dateHall, 120, "20:00",
                "05/01/2026", "A Minecraft Movie", 5.00);
        dateEvent2.updatePrice();
        assertEquals(4.5, dateEvent2.getCurrentTicketPrice(), "Price should be 4.50 but is " +
                dateEvent2.getCurrentTicketPrice());

    }
}
