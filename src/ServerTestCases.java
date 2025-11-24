import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * ServerTestCases
 *
 * Test cases for MovieTheaterServer
 * Starts the server main on its own within the @beforeclass on a seperate thread to run tests on the server
 * If the server class is already running or is run while the test cases are running, it will result in a binding error
 *
 * @author Jacob Young, L27
 *
 * @version Nov. 22, 2025
 */

public class ServerTestCases {

    private static ByteArrayOutputStream serverOutput;

    private static final int SERVER_PORT = 4443;

    private static final String CINEMA_FILE = "CinemaHallObjects.ser";
    private static final String THEATER_FILE = "TheaterObject.ser";
    private static final String SCHEDULE_FILE = "CinemaHallMovieSchedule.ser";
    private static final String EVENT_FILE = "CinemaHallMovieEvent.ser";

    @BeforeClass
    public static void startServer() throws Exception {

        // Capture server output
        serverOutput = new ByteArrayOutputStream();
        System.setOut(new PrintStream(serverOutput));
        String input = "no\nVIEW_SCHEDULE";
        ByteArrayInputStream bais = new ByteArrayInputStream(input.getBytes());
        System.setIn(bais);
        // Start server on a separate thread
        Thread serverThread = new Thread(() -> {
            try {
                MovieTheaterServer.main(new String[]{});
                System.setIn(System.in);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true);
        // According to Java documentation setting the serverThread to Daemon to true allows JVM to exit even if the
        // thread is running
        serverThread.start();

        // Give the server time to bind to port 4443
        Thread.sleep(1000);
    }

    @AfterClass
    public static void cleanup() {
        // Restore stdout after tests to its default behavior
        System.setOut(System.out);
        File file = new File(THEATER_FILE);
        File file2 = new File(CINEMA_FILE);
        File file3 = new File(EVENT_FILE);
        File file4 = new File(SCHEDULE_FILE);
        if (file.exists()) {
            file.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
        if (file3.exists()) {
            file3.delete();
        }
        if (file4.exists()) {
            file4.delete();
        }
    }

    private String getCapturedOutput() {
        return serverOutput.toString();
    }

    @Test
    public void testServerStarts() {
        String output = getCapturedOutput();

        // Only check for substring is correct
        assertTrue(
                output.contains("Server started on port " + SERVER_PORT)
        );
    }

    @Test(timeout=5000)
    public void testServerHandlesClientRequest() throws Exception {
        // Test to ensure that the server is receiving requests from the client, specifically commands such as
        // requests to view schedule
        Socket clientSocket = new Socket("localhost", SERVER_PORT);

        BufferedReader br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter pw = new PrintWriter(clientSocket.getOutputStream(), true);

        // send request to server to view schedule
        pw.println("VIEW_SCHEDULE");

        // get response
        String response = br.readLine();

        // Response should contain an empty schedule as schedule file does not have any assigned/created schedules yet
        assertEquals("EMPTY|No movies scheduled.", response);

        br.close();
        pw.close();
        clientSocket.close();
    }

    @Test(timeout=5000)
    public void createAccountDeleteAccountTest() throws Exception {
        // Test to ensure that the creating and deleting account works as intended

        // Connect to the running server
        Socket clientSocket = new Socket("localhost", SERVER_PORT);

        BufferedReader br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        PrintWriter pw = new PrintWriter(clientSocket.getOutputStream(), true);

        //Attempt to create a test account
        pw.println("CREATE_ACCOUNT|testuser|testpass");
        String createResponse = br.readLine();
        System.out.println("Create account response: " + createResponse);

        assertEquals("SUCCESS|Account created successfully!", createResponse);

        pw.println("DELETE_ACCOUNT|testuser|testpass");

        String deleteResponse = br.readLine();
        System.out.println("Delete account response: " + deleteResponse);

        assertEquals("SUCCESS|Account deleted successfully.", deleteResponse);

        br.close();
        pw.close();
        clientSocket.close();
    }

    @Test
    public void testCreateEvent() {
        CinemaHall hall = new CinemaHall(1, 20, 20);
        CinemaHallMovieSchedule schedule = new CinemaHallMovieSchedule();
        CinemaHallMovieEvent event = new CinemaHallMovieEvent(hall, 90, "15:00", "12-01-25", "A Minecraft Movie", 10);
        schedule.addMovieEvent(event);
    }

    @Test
    public void testMassBookSeats() throws SeatUnavailableException {
        CinemaHall hall = new CinemaHall(1, 20, 20);
        CinemaHallMovieSchedule schedule = new CinemaHallMovieSchedule();
        CinemaHallMovieEvent event = new CinemaHallMovieEvent(hall, 90, "15:00", "12-01-25", "A Minecraft Movie", 10);
        schedule.addMovieEvent(event);
        List<Seat> seats = event.massBookMethod(20);
        assertEquals(20, seats.size());
    }
}