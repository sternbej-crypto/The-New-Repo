import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.RunWith;
import org.junit.runner.notification.Failure;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.Scanner;

import java.lang.reflect.*; // USE THIS FOR PRIVATE METHODS

import static org.junit.Assert.assertEquals;

/**
 * ClientTestCases
 *
 * Test cases for MovieTheaterClient
 * Built off of Purdue CS's public test framework
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 20, 2025
 */
@RunWith(Enclosed.class)
public class ClientTestCases {
    public static void main(String[] args) {
        Result result = JUnitCore.runClasses(TestCase.class);
        System.out.printf("Test Count: %d.\n", result.getRunCount());
        if (result.wasSuccessful()) {
            System.out.printf("Excellent - all local tests ran successfully.\n");
        } else {
            System.out.printf("Tests failed: %d.\n", result.getFailureCount());
            for (Failure failure : result.getFailures()) {
                System.out.println(failure.toString());
            }
        }
    }

    /**
     * A set of public test cases.
     *
     * <p>Purdue University -- CS18000 -- Fall 2025</p>
     *
     * @author Purdue CS
     * @version September 26, 2025
     */
    public static class TestCase {
        private final PrintStream originalOutput = System.out;
        private final InputStream originalSysin = System.in;

        @SuppressWarnings("FieldCanBeLocal")
        private ByteArrayInputStream testIn;

        @SuppressWarnings("FieldCanBeLocal")
        private ByteArrayOutputStream testOut;

        @Before
        public void outputStart() {
            testOut = new ByteArrayOutputStream();
            System.setOut(new PrintStream(testOut));
        }

        @After
        public void restoreInputAndOutput() {
            System.setIn(originalSysin);
            System.setOut(originalOutput);
        }

        private String getOutput() {
            return testOut.toString();
        }

        @SuppressWarnings("SameParameterValue")
        private void receiveInput(String str) {
            testIn = new ByteArrayInputStream(str.getBytes());
            System.setIn(testIn);
        }

        @Test(timeout = 100)
        public void invalidInputTest() {
            String input = "4\nhelp\n\n3";
            String expected = "Welcome to Cinema Hall Reservation\n" +
                "\n" +
                "Login Menu\n" +
                "1. Create Account\n" +
                "2. Login\n" +
                "3. Exit\n" +
                "Choose an option:\n" +
                "4\n" +
                "Invalid option. Please try again.\n" +
                "\n" +
                "Login Menu\n" +
                "1. Create Account\n" +
                "2. Login\n" +
                "3. Exit\n" +
                "Choose an option:\n" +
                "help\n" +
                "Invalid option. Please try again.\n" +
                "\n" +
                "Login Menu\n" +
                "1. Create Account\n" +
                "2. Login\n" +
                "3. Exit\n" +
                "Choose an option:\n" +
                "\n" +
                "Invalid option. Please try again.\n" +
                "\n" +
                "Login Menu\n" +
                "1. Create Account\n" +
                "2. Login\n" +
                "3. Exit\n" +
                "Choose an option:\n" +
                "3\n" +
                "\n" +
                "Thank you for using Cinema Hall Reservations!";
            receiveInput(input);
            MovieTheaterClient.main(new String[0]);
            String stuOut = getOutput();
            assertEquals(expected, stuOut);
        }
    }
}