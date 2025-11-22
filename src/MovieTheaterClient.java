import java.util.Scanner;
import java.util.ArrayList;
import java.io.File;

/**
 * MovieTheaterClient*
 * Client-side main movie theater reservations
 * Handles account creation, login, deletion, seat reservations, and payment processing
 *
 * @author Juwon Adeyiolu, L27
 * @version Nov. 9, 2025
 */

public class MovieTheaterClient {
    private AccountDatabase accountDatabase;
    private CinemaHallMovieSchedule movieSchedule;
    private Account currentUser;

    public MovieTheaterClient() {
        this.accountDatabase = new AccountDatabase("accounts.txt");
        this.currentUser = null;

        ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
        this.movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));
    }

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        MovieTheaterClient client = new MovieTheaterClient();
        client.run(scan);
        scan.close();
    }

    public void run(Scanner scan) {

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
        System.out.println("\nCreate Account");

        System.out.println("Enter username: ");
        String username = scan.nextLine().trim();

        try {
            accountDatabase.getAccount(username, "");
            System.out.println("Username already exists.");
            return;
        } catch (AccountNotFoundException e) {
            // username doesn't exist
        }

        System.out.print("Enter password: ");
        String password = scan.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Username and password cannot be empty.");
            return;
        }

        //Create new account
        Account newAccount = new Account(username, password);
        accountDatabase.getAccounts().add(newAccount);

        if (accountDatabase.toFile("accounts.txt")) {
            System.out.println("Account create successfully!");
        } else {
            System.out.println("Error: Failed to save account.");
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

        if (!password.equals(currentUser.getPassword())) {
            System.out.println("Incorrect password. Account deletion cancelled.");
            return;
        }

        try {
            accountDatabase.deleteAccount(currentUser);
            accountDatabase.toFile("accounts.txt");

            System.out.println("Account deleted successfully.");
            currentUser = null;

        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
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
            CinemaHallMovieEvent matchingEvent = null;

            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getTheaterNumber() == toCancel.getSeat().getTheaterRoomNumber() &&
                        event.getStartTime().equals(toCancel.getTime())) {
                    matchingEvent = event;
                    break;
                }
            }

            if (matchingEvent == null) {
                System.out.println("Error: Could not find the movie event for this reservation.");
                return;
            }

            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            hall.cancelBooking(toCancel.getSeat().getRow(), toCancel.getSeat().getSeatNumber());

            currentUser.getReservations().remove(toCancel);

            accountDatabase.toFile("accounts.txt");
            movieSchedule.cinemaHallMovieScheduleWrite();

            System.out.println("Reservation cancelled successfully!");

        } catch (SeatNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (SeatUnavailableException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}