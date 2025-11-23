import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * CS 18000 MovieTheaterServer.java for Team Project
 * Handles all the data inputted by the client for their account credentials, movie events choices, and theater hall instances
 * @author Jack Sternberg sternbej-crypto, Email: sternbej@purdue.edu
 * @version November 21, 2025
 */


/**
 * MovieTheaterServer
 *
 * Handles multiple client connections for movie theater reservations
 * Manages all account and reservation data server-side
 * Each client gets its own thread for concurrent access
 *
 * @author Jack Sternberg, Juwon Adeyiolu
 * @version Nov. 21, 2025
 */


// TODO: Add a comment before each method explaining its expected behavior(or add it in the interface!)

public class MovieTheaterServer implements Runnable {
    private Socket socket;
    private String adminCode;
    private static AccountDatabase accountDatabase;
    private static CinemaHallMovieSchedule movieSchedule;
    private String openingHours;
    private String closingHours;
    private Clock clock;
    public MovieTheaterServer(Socket socket) {
        this.socket = socket;
        this.clock = Clock.systemDefaultZone();
        // Admin Code kept as a defined number for testing
        this.adminCode = "2407";
        this.openingHours = "";
        this.closingHours = "";
    }

    public static void main(String[] args) {
        // Load all the data once when server starts
        accountDatabase = new AccountDatabase("accounts.txt");
        ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
        movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));

        try {
            ServerSocket serverSocket = new ServerSocket(4443);
            System.out.println("Server started on port 4443");

            // Keep accepting new clients forever
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected");
                // Give each client their own thread
                MovieTheaterServer server = new MovieTheaterServer(clientSocket);
                Thread thread = new Thread(server);
                thread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void run() {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter pw = new PrintWriter(socket.getOutputStream());

            String request;
            // Keep reading client commands until they disconnect
            while ((request = br.readLine()) != null) {
                String[] parts = request.split("\\|");
                String command = parts[0];

                if (command.equals("CREATE_ACCOUNT")) {
                    String username = parts[1];
                    String password = parts[2];
                    String response = createAccount(username, password);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("LOGIN")) {
                    String username = parts[1];
                    String password = parts[2];
                    String response = login(username, password);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("DELETE_ACCOUNT")) {
                    String username = parts[1];
                    String password = parts[2];
                    String response = deleteAccount(username, password);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("VIEW_SCHEDULE")) {
                    String response = viewSchedule();
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("VIEW_RESERVATIONS")) {
                    String username = parts[1];
                    String response = viewReservations(username);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("RESERVE_SEAT")) {
                    String username = parts[1];
                    String row = parts[2];
                    int seatNum = Integer.parseInt(parts[3]);
                    int theaterNum = Integer.parseInt(parts[4]);
                    String time = parts[5];
                    String[] times = parts[5].split(":");
                    int timeHour = Integer.parseInt(times[0]);
                    int timeMinute = Integer.parseInt(times[1]);
                    Duration duration = Duration.parse(parts[5]);
                    long num = duration.toMillis();
                    String[] open = this.openingHours.split(":");
                    String[] close = this.closingHours.split(":");
                    int openHour = Integer.parseInt(open[0]);
                    int closeHour = Integer.parseInt(close[0]);
                    int openMinutes = Integer.parseInt(open[1]);
                    int closeMinutes = Integer.parseInt(close[1]);
                    if (timeHour < openHour || timeHour > closeHour || num > System.currentTimeMillis()) {
                        // Here is condition for invalid time. This reset may not work idk.
                        System.out.println("Invalid time!");
                        continue;
                    }

                    double price = Double.parseDouble(parts[6]);
                    String response = reserveSeat(username, row, seatNum, theaterNum, time, price);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("CANCEL_RESERVATION")) {
                    String username = parts[1];
                    int index = Integer.parseInt(parts[2]);
                    String response = cancelReservation(username, index);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("ADMIN")) {
                    System.out.println("Enter admin code");
                    String inp = parts[6];
                    if (inp.equals("2407")) {
                        System.out.println("Hello admin. What would you like to change today?");
                        String ne = parts[7];
                        if (ne.equals("CHANGE_OPENING_HOURS")) {
                            System.out.println("Enter new opening hours: ");
                            this.openingHours = parts[8];
                            this.setOpeningHours(openingHours);
                        } else if (ne.equals("CHANGE_CLOSING_HOURS")) {
                            System.out.println("Enter new closing hours: ");
                            this.closingHours = parts[9];
                            this.setClosingHours(closingHours);
                        }
                    }
                }
            }


        } catch (NumberFormatException e) {
            System.out.println("This is a wrong number format");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private synchronized String createAccount(String username, String password) {
        try {
            accountDatabase.getAccount(username, "");
            return "ERROR|Username already exists.";
        } catch (AccountNotFoundException e) {
        }

        if (username.isEmpty() || password.isEmpty()) {
            return "ERROR|Username and password cannot be empty.";
        }

        // Add new account and save to file
        Account newAccount = new Account(username, password);
        accountDatabase.getAccounts().add(newAccount);

        if (accountDatabase.toFile("accounts.txt")) {
            return "SUCCESS|Account created successfully!";
        } else {
            return "ERROR|Failed to save account.";
        }
    }

    private synchronized String login(String username, String password) {
        try {
            Account account = accountDatabase.getAccount(username, password);

            return "SUCCESS|Login successful!";
        } catch (AccountNotFoundException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private synchronized String deleteAccount(String username, String password) {
        try {
            // Find account, delete it, and save changes
            Account account = accountDatabase.getAccount(username, password);
            accountDatabase.deleteAccount(account);
            accountDatabase.toFile("accounts.txt");
            return "SUCCESS|Account deleted successfully.";
        } catch (AccountNotFoundException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private synchronized String viewSchedule() {
        ArrayList<CinemaHallMovieEvent> events = movieSchedule.getMovieEvents();
        if (events.isEmpty()) {
            return "EMPTY|No movies scheduled.";
        }

        // Build response with all movie events
        StringBuilder sb = new StringBuilder();
        sb.append("SCHEDULE");
        for (int i = 0; i < events.size(); i++) {
            sb.append("|").append(events.get(i).toString());
        }
        return sb.toString();
    }

    private synchronized String viewReservations(String username) {
        try {
            Account account = accountDatabase.getAccount(username, "");
            Object reservationsObj = account.getReservations();

            if (reservationsObj == null) {
                return "EMPTY|No reservations.";
            }

            ArrayList<Reservation> reservations = new ArrayList<>();
            if (reservationsObj instanceof ArrayList) {
                reservations = (ArrayList<Reservation>) reservationsObj;
            } else if (reservationsObj instanceof java.util.List) {
                for (Object obj : ((java.util.List) reservationsObj)) {
                    reservations.add((Reservation) obj);
                }
            }

            if (reservations.isEmpty()) {
                return "EMPTY|No reservations.";
            }

            // Build response with reservation details
            StringBuilder sb = new StringBuilder();
            sb.append("RESERVATIONS");
            for (int i = 0; i < reservations.size(); i++) {
                Reservation r = reservations.get(i);
                sb.append("|").append(r.getSeat().getRow()).append(",");
                sb.append(r.getSeat().getSeatNumber()).append(",");
                sb.append(r.getSeat().getTheaterRoomNumber()).append(",");
                sb.append(r.getTime()).append(",");
                sb.append(r.getPrice());
            }
            return sb.toString();
        } catch (AccountNotFoundException e) {
            return "ERROR|Account not found.";
        }
    }

    private synchronized String reserveSeat(String username, String row, int seatNum, int theaterNum, String time, double price) {
        try {
            Account account = accountDatabase.getAccount(username, "");

            // Find the movie event that matches theater and time
            CinemaHallMovieEvent matchingEvent = null;
            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getTheaterNumber() == theaterNum && event.getStartTime().equals(time)) {
                    matchingEvent = event;
                    break;
                }
            }

            if (matchingEvent == null) {
                return "ERROR|Could not find movie event.";
            }

            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            hall.bookSeats(row, seatNum);

            int rowIndex = 0;
            for (int i = 0; i < row.length(); i++) {
                char rowLetter = row.toUpperCase().charAt(i);
                rowIndex = rowIndex * 26 + (rowLetter - 'A' + 1);
            }
            rowIndex = rowIndex - 1;

            Seat seat = new Seat(row, rowIndex, seatNum, theaterNum);
            Reservation reservation = new Reservation(seat, time, price);

            // Add reservation to account's list
            Object reservationsObj = account.getReservations();
            if (reservationsObj instanceof java.util.List) {
                ((java.util.List<Reservation>) reservationsObj).add(reservation);
            }

            // Save everything to files
            accountDatabase.toFile("accounts.txt");
            movieSchedule.cinemaHallMovieScheduleWrite();

            return "SUCCESS|Seat reserved successfully!";
        } catch (AccountNotFoundException e) {
            return "ERROR|Account not found.";
        } catch (SeatNotFoundException e) {
            return "ERROR|" + e.getMessage();
        } catch (SeatUnavailableException e) {
            return "ERROR|" + e.getMessage();
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private synchronized String cancelReservation(String username, int index) {
        try {
            Account account = accountDatabase.getAccount(username, "");
            Object reservationsObj = account.getReservations();

            if (reservationsObj == null) {
                return "ERROR|Invalid reservation.";
            }

            // Convert to ArrayList to work with
            ArrayList<Reservation> reservations = new ArrayList<>();
            if (reservationsObj instanceof ArrayList) {
                reservations = (ArrayList<Reservation>) reservationsObj;
            } else if (reservationsObj instanceof java.util.List) {
                for (Object obj : ((java.util.List) reservationsObj)) {
                    reservations.add((Reservation) obj);
                }
            }

            if (reservations.isEmpty() || index < 0 || index >= reservations.size()) {
                return "ERROR|Invalid reservation.";
            }

            Reservation toCancel = reservations.get(index);

            // Find the matching movie event
            CinemaHallMovieEvent matchingEvent = null;
            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getTheaterNumber() == toCancel.getSeat().getTheaterRoomNumber() &&
                        event.getStartTime().equals(toCancel.getTime())) {
                    matchingEvent = event;
                    break;
                }
            }

            if (matchingEvent == null) {
                return "ERROR|Could not find movie event.";
            }

            // Free up the seat in the cinema hall
            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            hall.cancelBooking(toCancel.getSeat().getRow(), toCancel.getSeat().getSeatNumber());

            // Remove from account's reservation list
            if (reservationsObj instanceof java.util.List) {
                ((java.util.List<Reservation>) reservationsObj).remove(index);
            }

            // Save changes
            accountDatabase.toFile("accounts.txt");
            movieSchedule.cinemaHallMovieScheduleWrite();

            return "SUCCESS|Reservation cancelled successfully!";
        } catch (AccountNotFoundException e) {
            return "ERROR|Account not found.";
        } catch (SeatNotFoundException e) {
            return "ERROR|" + e.getMessage();
        } catch (SeatUnavailableException e) {
            return "ERROR|" + e.getMessage();
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }
    /**
     * Method to set the opening hours for the cinema hall schedule.
     * It validates the format and ensures the opening hours are before closing hours.
     * @param openingHours a string representing the opening hours in HH:mm format
     * @return String value which represents the status of the command and the associated message with it
     */


    private synchronized String setOpeningHours(String openingHours) {
        try {
            movieSchedule.setOpeningHours(openingHours);  // Set the opening hours for the movie schedule
            //movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
        } catch (IllegalArgumentException e) {
            return "ERROR|" + e.getMessage();  // If the opening hours are invalid
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();  // Handle any other exceptions
        }
        return "SUCCESS|Opening hours set to " + openingHours + " successfully!";
    }

    /**
     * Method to set the closing hours for the cinema hall schedule.
     * It validates the format and ensures the closing hours are after opening hours.
     * @param closingHours a string representing the closing hours in HH:mm format
     * @return String value which represents the status of the command and the associated message with it
     */

    private synchronized String setClosingHours(String closingHours) {
        try {
            movieSchedule.setClosingHours(closingHours);  // Set the closing hours for the movie schedule
            //movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
        } catch (IllegalArgumentException e) {
            return "ERROR|" + e.getMessage();  // If the closing hours are invalid
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();  // Handle any other exceptions
        }
        return "SUCCESS|Closing hours set to " + closingHours + " successfully!";
    }
}
