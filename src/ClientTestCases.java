import org.junit.*;
import org.junit.Assert.*;
import org.junit.jupiter.api.AfterEach;

import java.io.*;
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

    /**
     * tearDown resets the System outputs back to System.out and System.err.
     */
    @AfterEach
    public void tearDown() {
        System.setOut(OUT);
        System.setErr(ERR);
    }

    /**
     * testMainMenu tests closing the main menu.
     * Reflection is used to access the private method showMainMenu.
     */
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

    /**
     * testMainMenu2 tests a valid input on the main menu, as well as multiple invalid inputs.
     * showMainMenu is accessed through Reflection.
     */
    @Test
    public void testMainMenu2() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException,
        InstantiationException {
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

    /**
     * invalidAccountTest tests invalid login information when creating an account.
     * createAccount is accessed via reflection.
     */
    @Test
    public void invalidAccountTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException,
        IllegalAccessException {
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

    /**
     * invalidAccountTest2 further tests invalid login information when creating an account.
     * createAccount is accessed via reflection.
     */
    @Test
    public void invalidAccountTest2() throws NoSuchMethodException, InvocationTargetException, InstantiationException,
        IllegalAccessException {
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

    /**
     * logoutTest verifies that the logout function works properly.
     * logout is accessed via reflection.
     */
    @Test
    public void logoutTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException,
        IllegalAccessException {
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

    /**
     * sendToServerTest simulates creating an account
     * and sending/receiving information from the server related to the account.
     * createAccount is accessed via reflection, which is also how this class uses its own writer and reader
     * rather than the client-class fields.
     */
    @Test
    public void sendToServerTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException,
        IllegalAccessException, NoSuchFieldException {
        System.setOut(new PrintStream(OUT_STREAM));
        System.setErr(new PrintStream(ERR_STREAM));
        PrintWriter pw = new PrintWriter(System.out);
        StringReader response = new StringReader("SUCCESS|Account created successfully!");
        BufferedReader br = new BufferedReader(response);
        String input = "user\npass";
        Scanner scan = new Scanner(input);
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        Field print = clientClass.getDeclaredField("pw");
        Field write = clientClass.getDeclaredField("br");
        print.setAccessible(true);
        write.setAccessible(true);
        print.set(clientInstance, pw);
        write.set(clientInstance, br);
        Method create = clientClass.getDeclaredMethod("createAccount", Scanner.class);
        create.setAccessible(true);
        create.invoke(clientInstance, scan);
        String output = OUT_STREAM.toString().trim().replace("\r\n", "\n");
        String expected = "Error connecting to server.\n\nCreate Account\nEnter username:\nEnter password:\n" +
            "CREATE_ACCOUNT|user|pass\nAccount created successfully!";
        assertEquals(expected, output);
    }

    /**
     * sendToServerTest2 simulates logging into an account
     * and sending/receiving information from the server.
     * login is accessed via reflection, which is also how this class uses its own writer and reader
     * rather than the client-class fields.
     */
    @Test
    public void sendToServerTest2() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException {
        System.setOut(new PrintStream(OUT_STREAM));
        System.setErr(new PrintStream(ERR_STREAM));
        PrintWriter pw = new PrintWriter(System.out);
        StringReader response = new StringReader("SUCCESS|Login successful!");
        BufferedReader br = new BufferedReader(response);
        String input = "user\npass";
        Scanner scan = new Scanner(input);
        clientClass = MovieTheaterClient.class;
        clientInstance = clientClass.getDeclaredConstructor().newInstance();
        Field print = clientClass.getDeclaredField("pw");
        Field write = clientClass.getDeclaredField("br");
        print.setAccessible(true);
        write.setAccessible(true);
        print.set(clientInstance, pw);
        write.set(clientInstance, br);
        Method login = clientClass.getDeclaredMethod("login", Scanner.class);
        login.setAccessible(true);
        login.invoke(clientInstance, scan);
        String output = OUT_STREAM.toString().trim().replace("\r\n", "\n");
        String expected = "Error connecting to server.\n" +
            "\n" +
            "Login\n" +
            "Enter username:\n" +
            "Enter password:\n" +
            "LOGIN|user|pass\n" +
            "Login successful!";
        assertEquals(expected, output);
    }
}
