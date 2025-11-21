import java.io.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.io.*;
import java.net.*;

import java.util.List;
import java.time.Clock;
/**
 * MovieTheaterClient*
 * Client-side main movie theater reservations
 * Handles account creation, login, deletion, seat reservations, and payment processing
 *
 * @author Juwon Adeyiolu, L27
 * @version Nov. 9, 2025
 */

public class MovieTheaterClient implements MovieTheaterClientInterface {
    private static final int PORT = 443;
    private static final String SERVER_IP = "localhost";

    private Socket socket;
    private BufferedReader serverIn;
    private PrintWriter serverOut;

    private String currentUserUsername;
    private String currentUserPassword;

    private CinemaHallMovieSchedule movieSchedule;
    private Payment paymentValidator;
    private Account currentUser;
    private Reservation reserve;
    private Seat seat;

    private List<Reservation> reservations;
    private Clock clock;
    public MovieTheaterClient() {
        try {
            this.currentUserUsername = null;
            this.currentUserPassword = null;
        this.accountDatabase = new AccountDatabase("accounts.txt");
        this.paymentValidator = new Payment();
        this.currentUser = null;
        this.reserve = null;
        this.reservations = new ArrayList<>();

            ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
            this.movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));

            this.socket = new Socket(SERVER_IP, PORT);
            this.serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.serverOut = new PrintWriter(socket.getOutputStream(), true);

        } catch (IOException e) {
            System.err.println("Could not connect to server on " + SERVER_IP + ":" + PORT);
            System.err.println("Error: " + e.getMessage());
        }
        ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
        this.movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));
        this.seat = null;
        this.clock = Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        MovieTheaterClient client = new MovieTheaterClient();
        // Can we keep this or not? I just saw that the server was the class that needed Thread implementation instead of Client.
        while (true) {
            MovieTheaterClient client = new MovieTheaterClient();
            Thread cl = new Thread(client);
            cl.start();
            if (!cl.isAlive()) {
                return;
            }
        }


        if (client.socket != null && client.socket.isConnected()) {
            client.run(scan);
        } else {
            System.out.println("Client application terminated due to server connection failure.");
        }

        scan.close();
    }

    public void run(Scanner scan) {

        System.out.println("Welcome to Cinema Hall Reservation");
        boolean running = true;

        while (running) {
            if (currentUserUsername == null) { // Not logged in - show login menu
                running = showLoginMenu(scan);
            } else { // Logged in
                running = showMainMenu(scan);
            }
        }

        // Close connections on exit
        try {
            if (socket != null && !socket.isClosed()) {
                serverOut.println("EXIT");
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }

        System.out.println("\nThank you for using Cinema Hall Reservations!");
    }

    //Menu Methods

    //Display login menu for users who aren't logged in

    private boolean showLoginMenu(Scanner scan) {
        System.out.println("\nLogin Menu");
        System.out.println("1. Create Account");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.println("Choose an option:");

        String choice = scan.nextLine().trim();

        switch (choice) {
            case "1":
                createAccount(scan);
                break;
            case "2":
                login(scan);
                break;
            case "3":
                return false;
            default:
                System.out.println("Invalid option. Please try again.");
        }

        return true;
    }

    //Display main menu for logged-in users
    private boolean showMainMenu(Scanner scan) {
        System.out.println("Welcome, " + currentUserUsername + "!");
        System.out.println("1. View Movie Schedule");
        System.out.println("2. Reserve Seats");
        System.out.println("3. View My Reservations");
        System.out.println("4. Cancel Reservation");
        System.out.println("5. Delete Account");
        System.out.println("6. Logout");
        System.out.println("7. Exit");
        System.out.println("Choose an option:");

        String choice = scan.nextLine().trim();

        switch (choice) {
            case "1":
                viewMovieSchedule();
                break;
            case "2":
                reserveSeats(scan);
                break;
            case "3":
                viewMyReservations();
                break;
            case "4":
                cancelReservation(scan);
                break;
            case "5":
                deleteAccount(scan);
                break;
            case "6":
                logout();
                break;
            case "7":
                return false;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        return true;
    }

    //Account Management

    // Create a new user account
    private void createAccount(Scanner scan) {
        System.out.println("\nCreate Account");

        System.out.println("Enter username: ");
        String username = scan.nextLine().trim();
        System.out.println("Enter Password: ");
        String password = scan.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Username and password cannot be empty.");
            return;
        }
            System.out.println("Enter username: ");
            String username = scan.nextLine().trim();
            out.println(username + "\n");
            out.flush();
            try {
                //accountDatabase.getAccount(username, "");

                String in = br.readLine();
                if (in.charAt(0) == 'N') {
                    System.out.println("Username already exists.");
                    return;
                }
            } catch (AccountNotFoundException e) {
                // username doesn't exist
            }

            System.out.print("Enter password: ");
            String password = scan.nextLine().trim();
            out.println(password + "\n");
            out.flush();
            try {
                //accountDatabase.getAccount(username, "");
                String in = br.readLine();
                if (in.charAt(0) == 'N') {
                    System.out.println("Password already exists.");
                    return;
                }
            } catch (AccountNotFoundException e) {
                // username doesn't exist
            }
            if (username.isEmpty() || password.isEmpty()) {
                System.out.println("Error: Username and password cannot be empty.");
                return;
            }

        try {
            serverOut.println("CREATE_ACCOUNT");
            serverOut.println(username);
            serverOut.println(password);
            //Create new account
            // Problem: In Account constructor, it will create a default Account with a blank username and password with these parameters.
            // Add more parameters for reservation
            Account newAccount = new Account(username, password, reservations);
            String send = newAccount.toString();
            out.println(send + "\n");
            out.flush();
            accountDatabase.getAccounts().add(newAccount);

            String response = serverIn.readLine();

            if (response != null && response.startsWith("SUCCESS")) {
                System.out.println("Account created successfully!");
            } else {
                System.out.println("Error: Failed to create account on server. " + response);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            br.close();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Login to Existing account
    private void login(Scanner scan) {
        System.out.println("\nLogin");

        System.out.println("Enter username:");
        String username = scan.nextLine().trim();

        System.out.println("Enter password:");
        String password = scan.nextLine().trim();

        try {
            serverOut.println("LOGIN");
            serverOut.println(username);
            serverOut.println(password);

            String response = serverIn.readLine();

            if (response != null && response.startsWith("SUCCESS")) {
                currentUserUsername = username;
                currentUserPassword = password;
                System.out.println("Login successful!");
            } else {
                System.out.println("Login failed: " + (response != null ? response : "No response from server."));
                currentUserUsername = null;
                currentUserPassword = null;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            currentUserUsername = null;
            currentUserPassword = null;
        }
    }

    //logout current user
    private void logout() {
        System.out.println("Logging out...");
        currentUserUsername = null;
        currentUserPassword = null;
        System.out.println("Logged out successfully.");
    }

    //Delete the user's account
    private void deleteAccount(Scanner scan) {
        try {
            Socket socket = new Socket();
            BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream());
            System.out.println("\nDelete Account");
            System.out.println("Warning: This action cannot be undone!");
            System.out.print("Are you sure you want to delete your account? (y/n): ");

            String confirmation = scan.nextLine().trim().toLowerCase();

            if (confirmation.equals("n")) {
                System.out.println("Account deletion cancelled.");
                return;
            }

        System.out.print("Enter your password to confirm: ");
        String password = scan.nextLine().trim();

        if (!password.equals(currentUserPassword)) {
            System.out.println("Incorrect password. Account deletion cancelled.");
            return;
        }

        try {
            serverOut.println("DELETE_ACCOUNT");
            serverOut.println(currentUserUsername);
            serverOut.println(password);
            System.out.print("Enter your password to confirm: ");
            String password = scan.nextLine().trim();
            out.write(password + "\n");
            out.flush();
            String res =  br.readLine();
            if (res.equals("n")) {
                if (!password.equals(currentUser.getPassword())) {
                    System.out.println("Incorrect password. Account deletion cancelled.");
                    return;
                }
            }
            try {
                accountDatabase.deleteAccount(currentUser);
                accountDatabase.toFile("accounts.txt");

            String response = serverIn.readLine();

            if (response != null && response.startsWith("SUCCESS")) {
                System.out.println("Account deleted successfully.");
                currentUserUsername = null;
                currentUserPassword = null;
            } else {
                System.out.println("Account deletion failed on server: " + (response != null ? response : "No response."));
            }
        } catch (IOException e) {
            System.out.println("Communication error with server: " + e.getMessage());
                System.out.println("Account deleted successfully.");
                currentUser = null;

            } catch (AccountNotFoundException e) {
                System.out.println(e.getMessage());
            }


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Movie and Reservation Management

    //TODO
    private void viewMovieSchedule() {
        ArrayList<CinemaHallMovieEvent> even = this.movieSchedule.getMovieEvents();
        for (int i = 0; i < even.size(); i++) {
            System.out.println(even.get(i).toString());
        }
    }

    private void reserveSeats(Scanner scan) {
//        try {
//            System.out.println("Enter the theater room");
//            int theaterRoom = scan.nextInt();
//            scan.nextLine();
//            System.out.println("Enter row and row index of seat you would like to book");
//            String row = scan.nextLine().trim();
//            int rowIndex = scan.nextInt() - 1;
//            scan.nextLine();
//            int ro = Integer.parseInt(row);
//            seat = new Seat(row, rowIndex, ro, theaterRoom);
//            System.out.println("Enter a time");
//            String time = scan.nextLine().trim();
//            System.out.println("Are you a child, senior, or adult?");
//            String price = scan.nextLine().trim();
//            double p = Double.parseDouble(price);
//
//            reserve = new Reservation(seat, time, p);
//            reservations.add(reserve);
//        } catch (NumberFormatException e) {
//            System.out.println(e.getMessage());
//        }
        try {
            Socket socket = new Socket();
            BufferedReader buf = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream());
            boolean good = true;
            do {
                System.out.println("Enter a movie");
                String movieName = scan.nextLine().trim();
                ArrayList<CinemaHallMovieEvent> even = this.movieSchedule.getMovieEvents();
                for (int i = 0; i < even.size(); i++) {
                    if (movieName.equals(even.get(i).getMovieName())) {
                        System.out.println("Error in finding the movie you want");
                        good = false;
                    }
                }
                if (!good) {
                    continue;
                }
                System.out.println("Enter the theater room");
                int theaterRoom = scan.nextInt();
                scan.nextLine();
                System.out.println("Enter row and row index of seat you would like to book");
                String row = scan.nextLine().trim();
                int rowIndex = scan.nextInt() - 1;
                scan.nextLine();
                int ro = Integer.parseInt(row);
                seat = new Seat(row, rowIndex, ro, theaterRoom);
                if (seat.isLockedOut()) {
                    System.out.println("Seat has already been locked.");
                    continue;
                } else {
                    seat.setLockedOut(true);
                }
                System.out.println("Enter a time");
                String time = scan.nextLine().trim();
                out.write(time + "\n");
                out.flush();
                String accept = buf.readLine();
                if (accept.equals("X")) {
                    System.out.println("Time for this movie has already passed");
                    continue;

                }
                System.out.println("Are you a child, senior, or adult?");
                String price = scan.nextLine().trim();
                double p = Double.parseDouble(price);

                reserve = new Reservation(seat, time, p);
                reservations.add(reserve);
                good = false;
            } while (good);
        } catch (NumberFormatException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    private void cancelPendingReservations(CinemaHallReservations hall, ArrayList<Reservation> reservations) {
        for (Reservation r : reservations) {
            try {
                hall.cancelBooking(r.getSeat().getRow(), r.getSeat().getSeatNumber());
            } catch (Exception e) {
                // ignore for now
            }
        }
        System.out.println("All pending reservations have been cancelled.");
    }

    private void viewMyReservations() {
        try {
            serverOut.println("VIEW_RESERVATIONS");
            serverOut.println(currentUserUsername);
            String line;
            System.out.println("\nMy Reservations");
            while (!(line = serverIn.readLine()).equals("END_RESERVATIONS")) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void cancelReservation(Scanner scan) {
        System.out.println("\nCancel Reservation");
        System.out.print("Enter Reservation ID/Index to cancel: ");
        String reservationId = scan.nextLine().trim();

        if (reservationId.isEmpty()) {
            System.out.println("Error: Must enter a reservation ID.");
            return;
        }

        try {
            serverOut.println("CANCEL_RESERVATION");
            serverOut.println(currentUserUsername);
            serverOut.println(reservationId);

            String response = serverIn.readLine();
            if (response != null && response.startsWith("SUCCESS")) {
                System.out.println(response);
            } else {
                if (response == null) {
                System.out.println("Cancellation failed");
                } else {
                System.out.println("Cancellation failed: " + response);
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }


}