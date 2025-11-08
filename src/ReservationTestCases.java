import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * ReservationTestCases
 *
 * Test cases to check various methods in Reservation.java
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 4, 2025
 */


public class ReservationTestCases {
    private Reservation reservation1;
    private Reservation reservation2;
    private Reservation reservation3;
    private Reservation reservation4;

    private Seat seat1;
    private Seat seat2;

    @BeforeEach
    public void setup() throws SeatNotFoundException {
        CinemaHall hall = new CinemaHall(1, 30, 25);
        seat1 = new Seat("C", 2, 9, 1);
        reservation1 = new Reservation(hall.getSeat("C", 9), "9PM", 8.99);
        reservation2 = new Reservation("C;9;9PM;1;8.99", hall);

        seat2 = new Seat("AB", 27, 15, 4);
        reservation3 = new Reservation(hall.getSeat("AB", 15), "12AM", 8.99);
        reservation4 = new Reservation("AB;15;12AM;4;8.99", hall);
    }

    @Test
    public void checkReservationSeat() {
        assertTrue (reservation1.getSeat().toString().equals(seat1.toString()), "Reservation has: " +
                reservation1.getSeat().toString() + "but Seat has:" + seat1.toString());
    }
    @Test
    public void checkReservationToString() {
        assertTrue (reservation1.toString().equals(reservation2.toString()), "Reservation 1 and 2 toStrings " +
                "do not match! R1: " + reservation1.toString() + "\nR2: " + reservation2.toString());
    }

    @Test
    public void checkIsNotEqual() {
        assertFalse (reservation1.equals(reservation3), "Reservation1 and Reservation3 should not match!");
    }
}
