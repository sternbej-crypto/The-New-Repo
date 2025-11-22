import org.junit.*;
import org.junit.Assert.*;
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
    @Test
    public void testMainMenu()
        throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, InstantiationException {
        String input = "7";
        Class<?> clientClass = MovieTheaterClient.class;
        Object clientInstance = clientClass.getDeclaredConstructor().newInstance();
        Method mainMenu = clientClass.getDeclaredMethod("showMainMenu", Scanner.class);
        mainMenu.setAccessible(true);
        Scanner scan = new Scanner(input);
        Object result = mainMenu.invoke(clientInstance, scan);
        String output = result.toString();
        String expected = "false";
        assertEquals(expected, output);
    }

    @Test
    public void testMainMenu2()
        throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, InstantiationException {
        String input = "h\nanimal\n\n6";
        Class<?> clientClass = MovieTheaterClient.class;
        Object clientInstance = clientClass.getDeclaredConstructor().newInstance();
        Method mainMenu = clientClass.getDeclaredMethod("showMainMenu", Scanner.class);
        mainMenu.setAccessible(true);
        Scanner scan = new Scanner(input);
        Object result = mainMenu.invoke(clientInstance, scan);
        String output = result.toString();
        String expected = "true";
        assertEquals(expected, output);
    }
}
