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

/**
public class ReservationTestCases {
    private Reservation reservation1;
    private Reservation reservation2;
    private Reservation reservation3;
    private Reservation reservation4;

    private Seat seat1;
    private Seat seat2;

    @BeforeEach
    public void setup() {
        try {
        seat1 = new Seat("C", 2, 9, 1);
        CinemaHall cinemaHall = new CinemaHall();
        reservation1 = new Reservation(seat1, "9PM", 8.99);
        reservation2 = new Reservation("C;9;9PM;1;8.99", cinemaHall);

        seat2 = new Seat("AB", 27, 15, 4);
        reservation3 = new Reservation(seat2, "12AM", 0.99);
        reservation4 = new Reservation("AB;15;12AM;4;0.99", cinemaHall);
    }

    @Test
    public void checkReservation() {
            assertTrue(reservation1.getSeat().equals(seat1), "Reservation has: " +
                    reservation1.getSeat().toString() + "but Seat has:" + seat1.toString());
            assertThrows(SeatNotFoundException.class, () -> reservatio
        }

}
**/