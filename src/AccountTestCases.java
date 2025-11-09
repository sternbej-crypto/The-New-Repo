import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * CS 18000 Group Project -- AccountTestCases class
 *
 * Class which uses JUnit testing for the AccountTestCases class.
 *
 * This class creates account objects and does a compressive suite of tests, making sure that the program functions as
 * intended in all cases
 *
 * @author Jacob Young, L27
 *
 * @version November 6, 2025
 *
 */

public class AccountTestCases {

    private Account account1;
    private List<Seat> account1Reservations;

    @BeforeEach
    public void setUp() {
        // Setting up an account that has reservations for two seat objects
        Seat seat1 = new Seat("AD", 29, 8, 2);
        Seat seat2 = new Seat("D", 4, 4, 12);
        List<Reservation> seat1Reservations = new ArrayList<>();
        seat1Reservations.add(new Reservation(seat1, "12PM"));
        seat1Reservations.add(new Reservation(seat2, "9PM"));

        account1 = new Account("Daniel", "HeGAES", seat1Reservations);

    }

    @Test
    public void getUsernameTest() {
        // Test to ensure that the getUsername method returns the correct value
        assertTrue (account1.getUsername().equals("Daniel"), "Expected username to be returned is Daniel");

    }

    @Test
    public void getPasswordTest() {
        // Test to ensure that the getUsername method returns the correct value
        assertTrue (account1.getPassword().equals("HeGAES"), "Expected password to be returned is HeGAES");
    }

    @Test
    public void getReservationsTest() {
        // Test to ensure that Account object has the reserved seats and returns the right reservations List object
        Seat seat1Test =  new Seat("AD", 29, 8, 2);
        Seat seat2Test =  new Seat("D", 4, 4, 12);
        String time1Test = "12PM";
        String time2Test = "9PM";
        List<Reservation> seatsTest = account1.getReservations();

        assertTrue(seat1Test.isSeatEqual(seatsTest.get(0).getSeat()), "Expected result: True");
        assertTrue(time1Test.equals(seatsTest.get(0).getTime()), "Expected result: True");
        assertTrue(seat2Test.isSeatEqual(seatsTest.get(1).getSeat()), "Expected result: True");
        assertTrue(time2Test.equals(seatsTest.get(1).getTime()), "Expected result: True");
        assertFalse(seat2Test.isSeatEqual(seatsTest.get(0).getSeat()), "Expected result: False");
        assertFalse(time2Test.equals(seatsTest.get(0).getTime()), "Expected result: False");

    }



}
