import org.junit.*;
import org.junit.Assert.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.lang.reflect.*; // USE THIS FOR PRIVATE METHODS

import static org.junit.Assert.*;


/**
 * ClientTestCases
 *
 * Test cases for MovieTheaterClient. Private methods are accessed via reflection.
 * Note: Due to the means of accessing methods for this class not connecting to a server, it is fairly common for
 * test cases to throw errors (which are usually in place to ensure server connection is lost).
 * This is normal behavior.
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 20, 2025
 */

public class ClientTestCases {
    private Class<?> clientClass;
    private Object clientInstance;
    private final ByteArrayOutputStream OUT_STREAM = new ByteArrayOutputStream();
    private final ByteArrayOutputStream ERR_STREAM = new ByteArrayOutputStream();
    private final PrintStream OUT = System.out;
    private final PrintStream ERR = System.err;

    @AfterEach
    public void tearDown() {
        System.setOut(OUT);
        System.setErr(ERR);
    }

    @Test
    public void testMainMenu()
        throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, InstantiationException {
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        String input = "7";
        Method mainMenu = clientClass.getDeclaredMethod("showMainMenu", Scanner.class);
        mainMenu.setAccessible(true);
        Scanner scan = new Scanner(input);
        Object result = mainMenu.invoke(clientInstance, scan);
        String output = result.toString();
        String expected = "false";
        assertEquals(expected, output);
    }

    @Test
    public void testMainMenu2() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, InstantiationException {
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        String input = "h\nanimal\n\n6";
        Method mainMenu = clientClass.getDeclaredMethod("showMainMenu", Scanner.class);
        mainMenu.setAccessible(true);
        Scanner scan = new Scanner(input);
        Object result = mainMenu.invoke(clientInstance, scan);
        String output = result.toString();
        String expected = "true";
        assertEquals(expected, output);
    }

    @Test
    public void invalidAccountTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        System.setOut(new PrintStream(OUT_STREAM));
        System.setErr(new PrintStream(ERR_STREAM));
        String input = "\npassword";
        Method create = clientClass.getDeclaredMethod("createAccount", Scanner.class);
        create.setAccessible(true);
        Scanner scan = new Scanner(input);
        create.invoke(clientInstance, scan);
        String output = OUT_STREAM.toString().trim().replace("\r\n", "\n");
        String expected = "Create Account\n" +
            "Enter username:\n" +
            "Enter password:\n" +
            "Error: Username and password cannot be empty.";
        assertEquals(expected, output);
    }

    @Test
    public void invalidAccountTest2() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        System.setOut(new PrintStream(OUT_STREAM));
        System.setErr(new PrintStream(ERR_STREAM));
        String input = "username\n\n";
        Method create = clientClass.getDeclaredMethod("createAccount", Scanner.class);
        create.setAccessible(true);
        Scanner scan = new Scanner(input);
        create.invoke(clientInstance, scan);
        String output = OUT_STREAM.toString().trim().replace("\r\n", "\n");
        String expected = "Create Account\n" +
            "Enter username:\n" +
            "Enter password:\n" +
            "Error: Username and password cannot be empty.";
        assertEquals(expected, output);
    }

    @Test
    public void logoutTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        System.setOut(new PrintStream(OUT_STREAM));
        System.setErr(new PrintStream(ERR_STREAM));
        Method logout = clientClass.getDeclaredMethod("logout");
        logout.setAccessible(true);
        logout.invoke(clientInstance);
        String output = OUT_STREAM.toString().trim().replace("\r\n", "\n");
        String expected = "Logging out...\nLogged out successfully.";
        assertEquals(expected, output);
    }
}
