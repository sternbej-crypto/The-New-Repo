import java.io.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.net.*;
import java.util.List;
import java.time.Clock;
/**
 * MovieTheaterClient*
 * Client-side main menu system for the movie theater reservation system
 * Handles account creation, login, deletion, seat reservations, and payment processing
 *
 * @author Juwon Adeyiolu, L27
 * @version Nov. 9, 2025
 */

public class MovieTheaterClient implements Runnable {
    private AccountDatabase accountDatabase;
    private CinemaHallMovieSchedule movieSchedule;
    private Payment paymentValidator;
    private Account currentUser;
    private Reservation reserve;
    private Seat seat;

    private List<Reservation> reservations;
    private Clock clock;
    public MovieTheaterClient() {
        this.accountDatabase = new AccountDatabase("accounts.txt");
        this.paymentValidator = new Payment();
        this.currentUser = null;
        this.reserve = null;
        this.reservations = new ArrayList<>();

        ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
        this.movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));
        this.seat = null;
        this.clock = Clock.systemDefaultZone();
    }

    public static void main(String[] args) {
        // Can we keep this or not? I just saw that the server was the class that needed Thread implementation instead of Client.
        while (true) {
            MovieTheaterClient client = new MovieTheaterClient();
            Thread cl = new Thread(client);
            cl.start();
            if (!cl.isAlive()) {
                return;
            }
        }





    }

    public synchronized void run() {
        try {


            Scanner scan = new Scanner(System.in);
            System.out.println("Welcome to Cinema Hall Reservation");
            boolean running = true;



            while (running) {
                if (currentUser == null) {
                    // Not logged in - show login menu
                    running = showLoginMenu(scan);
                } else {
                    // Logged in - show main menu
                    running = showMainMenu(scan);
                }
            }

            accountDatabase.toObject();
            System.out.println("\nThank you for using Cinema Hall Reservations!");
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        boolean ch = true;
        while (ch) {
            switch (choice) {
                case "1":
                    ch = false;
                    createAccount(scan);
                    break;
                case "2":
                    ch = false;
                    login(scan);
                    break;
                case "3":

                    return false;
                default:
                    ch = true;
                    System.out.println("Invalid option. Please try again.");
            }
        }
        return true;
    }

    //Display main menu for logged-in users

    private boolean showMainMenu(Scanner scan) {
        System.out.println("Welcome, " + currentUser.getUsername() + "!");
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
        try {
            Socket socket = new Socket();
            BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream());

            System.out.println("\nCreate Account");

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

            //Create new account
            // Problem: In Account constructor, it will create a default Account with a blank username and password with these parameters.
            // Add more parameters for reservation
            Account newAccount = new Account(username, password, reservations);
            String send = newAccount.toString();
            out.println(send + "\n");
            out.flush();
            accountDatabase.getAccounts().add(newAccount);

            if (accountDatabase.toFile("accounts.txt")) {
                System.out.println("Account create successfully!");
            } else {
                System.out.println("Error: Failed to save account.");
            }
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
            currentUser = accountDatabase.getAccount(username, password);
            System.out.println("Login successful!");
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
            currentUser = null;
        }
    }

    //logout current user
    private void logout() {
        System.out.println("Logging out...");
        currentUser = null;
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

    //PHASE2
    private void viewMovieSchedule() {
        ArrayList<CinemaHallMovieEvent> even = this.movieSchedule.getMovieEvents();
        for (int i = 0; i < even.size(); i++) {
            System.out.println(even.get(i).toString());
        }
    }

    //PHASE2
    private void reserveSeats(Scanner scan) {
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
        System.out.println("\nMy Reservations");

        if (currentUser.getReservations() == null || currentUser.getReservations().isEmpty()) {
            System.out.println("You have no reservations.");
            return;
        }

        for (int i = 0; i < currentUser.getReservations().size(); i++) {
            Reservation r = currentUser.getReservations().get(i);
            System.out.printf("%d. Seat %s%d - %s - Theater %d - $%.2f%n",
                    i + 1,
                    r.getSeat().getRow(),
                    r.getSeat().getSeatNumber(),
                    r.getTime(),
                    r.getSeat().getTheaterRoomNumber(),
                    r.getPrice());
        }
    }

    private void cancelReservation(Scanner scan) {
        System.out.println("\nCancel Reservation");

        viewMyReservations();

        if (currentUser.getReservations() == null || currentUser.getReservations().isEmpty()) {
            return;
        }

        System.out.println("\nSelect reservation to cancel (enter number):");
        int choice;

        try {
            choice = Integer.parseInt(scan.nextLine().trim());
            if (choice < 1 || choice > currentUser.getReservations().size()) {
                System.out.println("Error: Invalid selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return;
        }

        Reservation toCancel = currentUser.getReservations().get(choice - 1);

        System.out.print("Are you sure you want to cancel this reservation? (y/n): ");
        String confirmation = scan.nextLine().trim().toLowerCase();

        if (confirmation.equals("n")) {
            System.out.println("Cancellation aborted.");
            return;
        }

        try {

            // PHASE2:
            // need to find the correct CinemaHallReservations object

            // Remove from user's reservations
            currentUser.getReservations().remove(toCancel);

            // Save changes
            accountDatabase.toFile("accounts.txt");

            System.out.println("Reservation cancelled successfully!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


}