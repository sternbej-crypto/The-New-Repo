import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;
import java.time.*;


/**
 * MovieTheaterServer
 * Handles multiple client connections for movie theater reservations
 * Manages all account and reservation data server-side
 * Each client gets its own thread for concurrent access
 *
 * @author Jack Sternberg, Juwon Adeyiolu, Jade Driscoll
 * @version Nov. 21, 2025
 */

public class MovieTheaterServer implements MovieTheaterServerInterface, Runnable {
    private Socket socket;
    private String adminCode;
    private static AccountDatabase accountDatabase;
    private static CinemaHallMovieSchedule movieSchedule;
    private String openingHours;
    private String closingHours;
    private Clock clock;
    private static Theater theater;
    private static boolean cinemaHallScheduleExists;
    private static boolean theaterExists;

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

        // First load the theater
        try {
            theater = Theater.readTheaterFromFile();
            theaterExists = true;
        } catch (NullPointerException e) {
            System.out.println("Theater file is empty or corrupted.");
            theaterExists = false;
        } catch (Exception e) {
            theaterExists = false;
        }

        // Now load accounts WITH the theater context
        accountDatabase = new AccountDatabase("accounts.txt", theater);

        try {
            movieSchedule = movieSchedule.readCinemaHallMovieScheduleFromFile();
            if (movieSchedule == null) {
                movieSchedule = new CinemaHallMovieSchedule();
            }
            cinemaHallScheduleExists = true;
        } catch (NullPointerException e) {
            System.out.println("Movie schedule file is empty or corrupted.");
            cinemaHallScheduleExists = false;
        } catch (Exception e) {
            cinemaHallScheduleExists = false;
        }

        try {
            Scanner scan = new Scanner(System.in);
            ServerSocket serverSocket = new ServerSocket(4443);
            System.out.println("Server started on port 4443");
            System.out.println("Would you like to access the admin menu?");
            String response = scan.nextLine();
            if (response.equalsIgnoreCase("yes") || response.equalsIgnoreCase("y")) {
                Account adminAccount = null;
                boolean keepGoing = true;
                //Login
                boolean validLogin = true;
                do {
                    System.out.println("Username:");
                    String username = scan.nextLine();
                    System.out.println("Password:");
                    String password = scan.nextLine();
                    if (!accountDatabase.isLoginValid(username, password)) {
                        validLogin = false;
                        System.out.println("Invalid username or password!");
                    } else {
                        adminAccount = accountDatabase.getAccount(username, password);
                        break;
                    }
                } while (!validLogin);
                if (!adminAccount.isAdmin()) {
                    adminAccount.setAdmin(true);
                }
                System.out.printf("Welcome, %s\n", adminAccount.getUsername());
                System.out.println("Would you like to run first-time setup?\n" +
                    "WARNING: If previously run, this may override previous options.");
                response = scan.nextLine();
                if (response.equalsIgnoreCase("yes") || response.equalsIgnoreCase("y")) {
                    System.out.println("Enter theater name:");
                    String theaterName = scan.nextLine();
                    createTheater(theaterName);
                    createSchedule();
                    System.out.println("Setup done!");
                }
                while (keepGoing) {
                    //ADMIN MENU
                    /*
                     * println will be used to generate a menu with different options
                     * each option will call a different method to do that task
                     */
                    System.out.println("Please select an option:\n" +
                        "1. Set hours of operation\n" +
                        "2. Add/Modify event\n" +
                        "3. Mass book seats\n" +
                        "4. Add/Modify CinemaHall\n" +
                        "5. Lock out seats\n" +
                        "6. Set base ticket price\n" +
                        "7. Exit");
                    response = scan.nextLine();
                    if (response.equals("1")) {
                        while (true) {
                            System.out.println("Please select an option:\n" +
                                    "1. Set opening hours\n" +
                                    "2. Set closing hours\n" +
                                    "3. Exit");
                            response = scan.nextLine();

                            if (response.equalsIgnoreCase("1")) {
                                while (true) {
                                    System.out.println("Please input the opening hours(HH:MM  in 24 hour time):");
                                    String operationResult = setOpeningHours(scan.nextLine());
                                    // Regex to divide by is |
                                    // Second value contains the message with details on success or failure
                                    String[] result =  operationResult.split(": ");
                                    if (result[0].equals("Error")) {
                                        System.out.println(result[1]);
                                        continue;
                                    } else if (result[0].equals("Success")) {
                                        System.out.println(result[1]);
                                        break;
                                    }
                                }
                                break;
                            } else if (response.equalsIgnoreCase("2")) {
                                while (true) {
                                    System.out.println("Please input the closing hours(HH:MM  in 24 hour time):");
                                    String operationResult = setClosingHours(scan.nextLine());
                                    // Regex to divide by is |
                                    // Second value contains the message with details on success or failure
                                    String[] result =  operationResult.split(": ");
                                    if (result[0].equals("Error")) {
                                        System.out.println(result[1]);
                                        continue;
                                    } else if (result[0].equals("Success")) {
                                        System.out.println(result[1]);
                                        break;
                                    }
                                }
                                break;
                            } else if (response.equalsIgnoreCase("3")) {
                                break;
                            } else {
                                System.out.println("Invalid input.");
                            }
                        }
                    } else if (response.equals("2")) {

                        while (true) {
                            System.out.println("Please select an option:\n" +
                                    "1. Create a new movie screening\n" +
                                    "2. Delete a movie screening \n" +
                                    "3. Exit");
                            response = scan.nextLine();

                            if (response.equalsIgnoreCase("1")) {
                                int theaterNumber;
                                int movieLength = 0;
                                double price;
                                String movieName;
                                String timeStart;
                                String date;

                                while (true) {
                                    System.out.println("Please input number of cinema hall you would like the screening"
                                            + " to take place in");
                                    String numberOfCinemaHall = scan.nextLine();

                                    try {
                                        theaterNumber = Integer.parseInt(numberOfCinemaHall);
                                        break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid number.");
                                    }
                                }

                                System.out.println("Please input the name of the movie");
                                movieName =  scan.nextLine();
                                while (true) {
                                    System.out.println("Please input the duration of the movie (in minutes)");
                                    String duration = scan.nextLine();
                                    try {
                                        movieLength = Integer.parseInt(duration);
                                        break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid number.");
                                    }
                                }

                                while (true) {
                                    System.out.println("Please input the start time of the movie (HH:MM)" +
                                            " in 24 hour time");
                                    timeStart = scan.nextLine();
                                    if (timeStart.matches("^(?:[01]\\d|2[0-3]):([0-5]\\d)$")) {
                                        // Split the input into hours and minutes
                                        String[] timeParts = timeStart.split(":");
                                        int hours = Integer.parseInt(timeParts[0]);
                                        int minutes = Integer.parseInt(timeParts[1]);
                                        break;
                                    } else {
                                        System.out.println("Invalid time format. Please enter a valid time in the" +
                                                " format HH:MM (24-hour time).");
                                    }
                                }

                                while (true) {
                                    System.out.println("Please input the date of the movie(MM-DD-YY)");
                                    date = scan.nextLine();


                                    if (date.matches("^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])-\\d{2}$")) {
                                        // Split the date into month, day, and year
                                        String[] dateParts = date.split("-");
                                        int month = Integer.parseInt(dateParts[0]);
                                        int day = Integer.parseInt(dateParts[1]);
                                        int year = Integer.parseInt(dateParts[2]);

                                        // Further check if the day is valid for the given month (basic validation)
                                        if ((month == 2 && day > 29) || // February has max 29 days(Specific edge case)
                                                (month == 4 || month == 6 || month == 9 || month == 11) && day > 30 ||
                                                day > 31) { // All other months have max 31 days
                                            System.out.println("Invalid day for the given month. Please try again.");
                                        } else {
                                            break;  // Exit loop after valid date input
                                        }
                                    } else {
                                        System.out.println("Invalid date format. Please enter a date in the format" +
                                                " MM-DD-YY.");
                                    }
                                }

                                while (true) {
                                    System.out.println("Please input the base ticket price");
                                    String baseTicketPrice = scan.nextLine();
                                    try {
                                        price = Double.parseDouble(baseTicketPrice);
                                        break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid price.");
                                    }
                                }

                                String operationResult = createEvent(theaterNumber, movieLength,
                                        timeStart, date, movieName, price);
                                String[] result = operationResult.split(": ");
                                if (result[0].equals("Error")) {
                                    System.out.println(result[1]);
                                } else if(result[0].equals("Success")) {
                                    System.out.println(result[1]);
                                }
                                break;
                            } else if (response.equalsIgnoreCase("2")) {
                                while (true) {
                                    int theaterNumber;
                                    String movieName;
                                    String timeStart;
                                    String date;

                                    while (true) {
                                        System.out.println("Please input number of cinema hall you would " +
                                            "like the screening to take place in");
                                        String numberOfCinemaHall = scan.nextLine();

                                        try {
                                            theaterNumber = Integer.parseInt(numberOfCinemaHall);
                                            break;
                                        }  catch (NumberFormatException e) {
                                            System.out.println("Invalid number.");
                                        }
                                    }

                                    System.out.println("Please input the name of the movie");
                                    movieName =  scan.nextLine();


                                    while (true) {
                                        System.out.println("Please input the start time of the movie(HH:MM)" +
                                                " in 24 hour time");
                                        timeStart = scan.nextLine();
                                        if (timeStart.matches("^(?:[01]\\d|2[0-3]):([0-5]\\d)$")) {
                                            // Split the input into hours and minutes
                                            String[] timeParts = timeStart.split(":");
                                            int hours = Integer.parseInt(timeParts[0]);
                                            int minutes = Integer.parseInt(timeParts[1]);
                                            break;
                                        } else {
                                            System.out.println("Invalid time format. Please enter a valid time in the" +
                                                    " format HH:MM (24-hour time).");
                                        }
                                    }

                                    while (true) {
                                        System.out.println("Please input the date of the movie(MM-DD-YY");
                                        date = scan.nextLine();


                                        if (date.matches("^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])-\\d{2}$")) {
                                            // Split the date into month, day, and year
                                            String[] dateParts = date.split("-");
                                            int month = Integer.parseInt(dateParts[0]);
                                            int day = Integer.parseInt(dateParts[1]);
                                            int year = Integer.parseInt(dateParts[2]);

                                            // Further check if the day is valid for the given month (basic validation)
                                            if ((month == 2 && day > 29) || // February has 29 days(Specific edge case)
                                                    (month == 4 || month == 6 || month == 9 || month == 11)
                                                        && day > 30 || day > 31) { // All other months have max 31 days
                                                System.out.println("Invalid day for the given month. " +
                                                    "Please try again.");
                                            } else {
                                                break;  // Exit loop after valid date input
                                            }
                                        } else {
                                            System.out.println("Invalid date format. Please enter a date in " +
                                                "the format MM-DD-YY.");
                                        }
                                    }


                                    String operationResult = removeEvent(theaterNumber, movieName, date, timeStart);
                                    String[] result = operationResult.split(": ");
                                    if (result[0].equals("Error")) {
                                        System.out.println(result[1]);
                                    } else if(result[0].equals("Success")) {
                                        System.out.println(result[1]);
                                    }
                                    break;

                                }
                            } else if (response.equalsIgnoreCase("3")) {
                                break;
                            } else {
                                System.out.println("Invalid input.");
                            }
                        }
                    } else if (response.equals("3")) {
                        massBookSeats(scan, adminAccount.getUsername());
                    } else if (response.equals("4")) {
                        cinemaHallAddRemove(scan);
                    } else if (response.equals("5")) {
                        lockSeat(scan);
                    } else if (response.equals("6")) {
                        setPrice(scan);
                    } else if (response.equals("7")) {
                        System.out.println("Logging out...");
                        keepGoing = false;
                    } else {
                        System.out.println("Invalid input.");
                    }
                }
            }
            // Keep accepting new clients forever
            System.out.println("Server is ready to accept clients.");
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
                    double price = Double.parseDouble(parts[6]);

                    // Extract payment info (last 4 parameters)
                    String card = "";
                    String expiry = "";
                    String cvv = "";
                    String name = "";

                    if (parts.length > 10) {
                        card = parts[7];
                        expiry = parts[8];
                        cvv = parts[9];
                        name = parts[10];
                    }

                    String response = reserveSeat(username, row, seatNum, theaterNum, time, price,
                            card, expiry, cvv, name);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("CANCEL_RESERVATION")) {
                    String username = parts[1];
                    int index = Integer.parseInt(parts[2]);
                    String response = cancelReservation(username, index);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("GET_SEATING")) {
                    int theaterNum = Integer.parseInt(parts[1]);
                    String time = parts[2];
                    String response = getSeatingChart(theaterNum, time);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("FIND_EVENT")) {
                    String movieName = parts[1];
                    String date = parts[2];
                    String time = parts[3];
                    String response = findEventTheater(movieName, date, time);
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
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("User disconnected from server");
        }
    }

    private static synchronized void setPrice(Scanner scan) {

        CinemaHallMovieEvent event = null;
        do {
            try {
                System.out.println("Event Lookup:");
                System.out.println("Enter Movie Name:");
                String movieName = scan.nextLine();
                System.out.println("Enter Date:");
                String date = scan.nextLine();
                System.out.println("Enter Start Time:");
                String startTime = scan.nextLine();
                System.out.println("Enter Theater Number:");
                int theaterNumber = Integer.parseInt(scan.nextLine());
                event = movieSchedule.findCinemaHallMovieEvent(movieName, date, startTime, theaterNumber);
            } catch (NumberFormatException e) {
                System.out.println("Error: Not a Number");
                System.out.println("Do you want to retry?");
                String response = scan.nextLine();
                if (!response.equals("yes")) {
                    return;
                }
            } catch (CinemaHallEventNotFoundException e) {
                System.out.println("Error: Cinema Hall Event not found");
                System.out.println("Do you want to retry?");
                String response = scan.nextLine();
                if (!response.equals("yes")) {
                    return;
                }
            }
        } while (event != null);
        System.out.println("Current base price is " + event.getBaseTicketPrice());
        do {
            System.out.println("Set new base price:");
            try {
                double newBasePrice = Double.parseDouble(scan.nextLine());
                if (newBasePrice < 0) {
                    System.out.println("Base price cannot be negative.");
                } else {
                    event.setBaseTicketPrice(newBasePrice);
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        } while (true);
        System.out.println("Base price set to " + event.getBaseTicketPrice());
    }

    private synchronized String createAccount(String username, String password) {
        try {
            accountDatabase.getAccount(username, "");
            return "Error: Username already exists.";
        } catch (AccountNotFoundException e) {
            String error = e.getMessage(); //since catch block cannot be empty
        }

        if (username.isEmpty() || password.isEmpty()) {
            return "Error: Username and password cannot be empty.";
        }

        // Add new account and save to file
        Account newAccount = new Account(username, password);
        accountDatabase.getAccounts().add(newAccount);

        if (accountDatabase.toFile("accounts.txt")) {
            return "SUCCESS|Account created successfully!";
        } else {
            return "Error: Failed to save account.";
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
            return "ERROR|Incorrect Password.";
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
            sb.append("|");
            sb.append(events.get(i).toString());
        }
        return sb.toString();
    }

    private synchronized String viewReservations(String username) {
        try {
            Account account = accountDatabase.getAccount(username);
            Object reservationsObj = account.getReservations();

            if (reservationsObj == null) {
                return "EMPTY|No reservations.";
            }

            ArrayList<Reservation> reservations = new ArrayList<>();
            if (reservationsObj instanceof ArrayList) {
                reservations = (ArrayList<Reservation>) reservationsObj;
            } else if (reservationsObj instanceof List) {
                for (Object obj : ((List) reservationsObj)) {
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
            return "Error: Account not found.";
        }
    }

    private synchronized String reserveSeat(String username, String row, int seatNum, int theaterNum,
                                            String time, double price,
                                            String card, String expiry, String cvv, String name) {
        try {
            Account account = accountDatabase.getAccount(username);

            // Validate payment info
            String paymentError = validatePayment(card, expiry, cvv, name, price);
            if (paymentError != null) {
                return "ERROR|" + paymentError;
            }

            // Find the movie event that matches theater and time
            CinemaHallMovieEvent matchingEvent = null;
            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getTheaterNumber() == theaterNum && event.getStartTime().equals(time)) {
                    matchingEvent = event;
                    break;
                }
            }

            if (matchingEvent == null) {
                return "Error: Could not find movie event.";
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

            // Add payment info to reservation (optional - you can store it if needed)
            System.out.println("Payment processed for " + name +
                    ": Card ending in " + card.substring(Math.max(0, card.length() - 4)) +
                    " Amount: $" + price);

            // Add reservation to account's list
            Object reservationsObj = account.getReservations();
            if (reservationsObj instanceof List) {
                ((List<Reservation>) reservationsObj).add(reservation);
            }
            account.setReservations((ArrayList<Reservation>) reservationsObj);

            // Save everything to files
            accountDatabase.toFile("accounts.txt");
            movieSchedule.writeCinemaHallMovieScheduleToFile();

            return "SUCCESS|Seat reserved successfully! Payment processed for " + name;
        } catch (AccountNotFoundException e) {
            e.printStackTrace();
            return "Error: Account not found.";
        } catch (SeatNotFoundException e) {
            return "Error: " + e.getMessage();
        } catch (SeatUnavailableException e) {
            return "Error: " + e.getMessage();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String validatePayment(String card, String expiry, String cvv, String name, double price) {
        if (card == null || card.trim().isEmpty()) {
            return "Card number is required";
        }

        if (expiry == null || expiry.trim().isEmpty()) {
            return "Expiry date is required";
        }

        if (cvv == null || cvv.trim().isEmpty()) {
            return "CVV is required";
        }

        if (name == null || name.trim().isEmpty()) {
            return "Cardholder name is required";
        }

        if (price <= 0) {
            return "Invalid price amount";
        }

        // Validate card number
        if (!card.matches("\\d{13,16}")) {
            return "Card number must be 13-16 digits";
        }

        // Validate expiry
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return "Expiry must be in MM/YY format";
        }

        // Validate CVV
        if (!cvv.matches("\\d{3,4}")) {
            return "CVV must be 3 or 4 digits";
        }

        // Expiry check (not expired)
        try {
            String[] parts = expiry.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]) + 2000; // Convert YY to YYYY

            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.YearMonth expiryYM = java.time.YearMonth.of(year, month);

            if (expiryYM.isBefore(java.time.YearMonth.from(now))) {
                return "Card has expired";
            }
        } catch (Exception e) {
            return "Invalid expiry date";
        }

        return null; // No errors
    }

    private synchronized String cancelReservation(String username, int index) {
        try {
            Account account = accountDatabase.getAccount(username);
            Object reservationsObj = account.getReservations();

            if (reservationsObj == null) {
                return "Error: Invalid reservation.";
            }

            // Convert to ArrayList to work with
            ArrayList<Reservation> reservations = new ArrayList<>();
            if (reservationsObj instanceof ArrayList) {
                reservations = (ArrayList<Reservation>) reservationsObj;
            } else if (reservationsObj instanceof List) {
                for (Object obj : ((List) reservationsObj)) {
                    reservations.add((Reservation) obj);
                }
            }

            if (reservations.isEmpty() || index < 0 || index >= reservations.size()) {
                return "Error: Invalid reservation.";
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
                return "Error: Could not find movie event.";
            }

            // Free up the seat in the cinema hall
            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            hall.cancelBooking(toCancel.getSeat().getRow(), toCancel.getSeat().getSeatNumber());

            // Remove from account's reservation list
            if (reservationsObj instanceof List) {
                ((List<Reservation>) reservationsObj).remove(index);
            }

            // Save changes
            accountDatabase.toFile("accounts.txt");
            movieSchedule.writeCinemaHallMovieScheduleToFile();

            return "SUCCESS|Reservation cancelled successfully!";
        } catch (AccountNotFoundException e) {
            return "Error: Account not found.";
        } catch (SeatNotFoundException e) {
            return "Error: " + e.getMessage();
        } catch (SeatUnavailableException e) {
            return "Error: " + e.getMessage();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Method to create a new theater object
     * @param theaterName name of the theater to create
     * @return String value which represents the status of the command and the associated message with it
     */

    public static synchronized String createTheater(String theaterName) {
        try {
            // Check to prevent the user from overriding the current theater
            if (theater != null) {
                return "Error: The theater already exists.";
            }
            // Performs theater creation with synchronized access
            theater = new Theater(theaterName);
            theater.writeTheaterToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success: " + theaterName + " created successfully!";
    }


    /**
     * Method to create a new cinemaHall object and then add it to the list of cinemaHall Objects in the theater class
     * @param theaterRoomNumber int value that represents the CinemaHall number
     * @param totalRows int value that represents the number of total rows
     * @param seatsPerRow int value that represents the seats per row
     * @return String value which represents the status of the command and the associated message with it
     */

    public static synchronized String createCinemaHall(int theaterRoomNumber, int totalRows, int seatsPerRow) {
        try {
            theater.addCinemaHall(new CinemaHall(theaterRoomNumber, totalRows, seatsPerRow));
            theater.writeTheaterToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success: " + theaterRoomNumber + " created successfully!";
    }

    /**
     * Method which deletes a specified cinemaHall if it exists
     * @param theaterRoomNumber Cinema Hall to delete(identified by its room number)
     * @return String value which represents the status of the command and the associated message with it
     */

    public static synchronized String deleteCinemaHall(int theaterRoomNumber) {
        try {
            theater.removeCinemaHall(theaterRoomNumber);
            theater.writeTheaterToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success:" + theaterRoomNumber + " deleted successfully!";
    }

    /**
     * Method to set the opening hours for the cinema hall schedule.
     * It validates the format and ensures the opening hours are before closing hours.
     * @param openingHours a string representing the opening hours in HH:mm format
     * @return String value which represents the status of the command and the associated message with it
     */


    private synchronized static String setOpeningHours(String openingHours) {
        try {
            movieSchedule.setOpeningHours(openingHours);  // Set the opening hours for the movie schedule
            movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();  // If the opening hours are invalid
        } catch (Exception e) {
            return "Error: " + e.getMessage();  // Handle any other exceptions
        }
        return "Success: Opening hours set to " + openingHours + " successfully!";
    }

    /**
     * Method to set the closing hours for the cinema hall schedule.
     * It validates the format and ensures the closing hours are after opening hours.
     * @param closingHours a string representing the closing hours in HH:mm format
     * @return String value which represents the status of the command and the associated message with it
     */

    private synchronized static String setClosingHours(String closingHours) {
        try {
            movieSchedule.setClosingHours(closingHours);  // Set the closing hours for the movie schedule
            movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();  // If the closing hours are invalid
        } catch (Exception e) {
            return "Error: " + e.getMessage();  // Handle any other exceptions
        }
        return "Success: Closing hours set to " + closingHours + " successfully!";
    }

    /**
     * Method to create a movie schedule object
     * It will by default be empty
     * @return String value which represents the status of the command and the associated message with it
     */

    public static synchronized String createSchedule() {
        try {
            // Checks to see if the user would override a current schedule
            if (movieSchedule != null) {
                return "Error: Movie schedule already exists.";
            }
            movieSchedule = new CinemaHallMovieSchedule();
            movieSchedule.writeCinemaHallMovieScheduleToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success: Movie Schedule created successfully!";
    }

    /**
     * Method to mass book seats for a specific movie event and assign them to admin's account
     * @param scan Scanner
     * @param adminUsername username of admin booking seats
     */
    public static synchronized void massBookSeats(Scanner scan, String adminUsername) {
        try {
            if (movieSchedule == null) {
                System.out.println("Error: Movie schedule does not exist.");
                return;
            }

            System.out.println("\nMass Book Seats:");
            System.out.println("Enter movie name:");
            String movieName = scan.nextLine();
            System.out.println("Enter date (MM-dd-yy):");
            String date = scan.nextLine();
            System.out.println("Enter start time (HH:mm):");
            String startTime = scan.nextLine();
            System.out.println("Enter theater number:");
            int theaterNumber = Integer.parseInt(scan.nextLine());
            System.out.println("Enter number of seats to book:");
            int numberOfSeats = Integer.parseInt(scan.nextLine());
            System.out.println("Enter price per seat:");
            double price = Double.parseDouble(scan.nextLine());

            // Get the admin account
            Account adminAccount = null;
            for (int i = 0; i < accountDatabase.getAccounts().size(); i++) {
                Account account = accountDatabase.getAccounts().get(i);
                if (account.getUsername().equals(adminUsername)) {
                    adminAccount = account;
                    break;
                }
            }

            if (adminAccount == null) {
                System.out.println("Error: Admin account not found.");
                return;
            }

            CinemaHallMovieEvent event = movieSchedule.findCinemaHallMovieEvent(movieName, date, startTime,
                    theaterNumber);

            // Check if there are enough available seats
            if (event.getAvailableSeats() < numberOfSeats) {
                System.out.println("Error: Not enough available seats. Only " + event.getAvailableSeats() +
                        " seats available.");
                return;
            }

            // Mass book the seats
            List<Seat> bookedSeats = event.massBookMethod(numberOfSeats);

            // Create reservations for each seat and add them to admin's account
            List<Reservation> adminReservations = adminAccount.getReservations();
            for (int i = 0; i < bookedSeats.size(); i++) {
                Seat seat = bookedSeats.get(i);
                Reservation newReservation = new Reservation(seat, startTime, price);
                adminReservations.add(newReservation);
            }

            // Save the changes to files
            movieSchedule.writeCinemaHallMovieScheduleToFile();
            accountDatabase.toFile("accounts.txt");

            System.out.print("Successfully booked " + numberOfSeats + " seats for " + adminUsername + ": ");
            for (int i = 0; i < bookedSeats.size(); i++) {
                Seat seat = bookedSeats.get(i);
                System.out.print(seat.getRow() + seat.getSeatNumber());
                if (i < bookedSeats.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();

        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter valid numbers.");
        } catch (CinemaHallEventNotFoundException e) {
            System.out.println("Error: Movie event not found.");
        } catch (SeatUnavailableException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: An error occurred while booking seats: " + e.getMessage());
        }
    }

    /**
     * Method to lock out a specific seat for a movie event
     * @param scan Scanner object which is used to read user input from the terminal
     */
    public static synchronized void lockSeat(Scanner scan) {
        try {
            if (movieSchedule == null) {
                System.out.println("Error: Movie schedule does not exist.");
                return;
            }

            System.out.println("\nLock Seat:");
            System.out.println("Enter movie name:");
            String movieName = scan.nextLine();
            System.out.println("Enter date (MM-dd-yy):");
            String date = scan.nextLine();
            System.out.println("Enter start time (HH:mm):");
            String startTime = scan.nextLine();
            System.out.println("Enter theater number:");
            int theaterNumber = Integer.parseInt(scan.nextLine());
            System.out.println("Enter seat row:");
            String row = scan.nextLine();
            System.out.println("Enter seat number:");
            int seatNumber = Integer.parseInt(scan.nextLine());

            CinemaHallMovieEvent event = movieSchedule.findCinemaHallMovieEvent(movieName, date, startTime,
                    theaterNumber);

            // Lock the seat
            event.seatLock(row, seatNumber);

            // Save the changes to file
            movieSchedule.writeCinemaHallMovieScheduleToFile();

            System.out.println("Seat " + row + seatNumber + " locked successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter valid numbers.");
        } catch (CinemaHallEventNotFoundException e) {
            System.out.println("Error: Movie event not found.");
        } catch (SeatNotFoundException e) {
            System.out.println("Error: Seat does not exist.");
        } catch (SeatUnavailableException e) {
            System.out.println("Error: Seat is already locked.");
        } catch (Exception e) {
            System.out.println("Error: An error occurred while locking the seat: " + e.getMessage());
        }
    }

    /**
     * Creates an event based on the given parameters and then writes it to a file
     * @param cinemaHallNumber cinema hall event takes place in
     * @param movieLength length of movie
     * @param startTime start time of the movie
     * @param date date of the movie
     * @param movieName name of the movie
     * @param baseTicketPrice ticket price of the movie
     * @return String value of success or failure oof
     */
    public static synchronized String createEvent(int cinemaHallNumber, int movieLength, String startTime,
                                                  String date, String movieName, double baseTicketPrice) {
        try {
            CinemaHall cinemaHall = theater.findCinemaHall(cinemaHallNumber);
            CinemaHallMovieEvent cinemaHallMovieEvent = new CinemaHallMovieEvent(cinemaHall, movieLength, startTime,
                    date, movieName, baseTicketPrice);
            movieSchedule.addMovieEvent(cinemaHallMovieEvent);
            movieSchedule.writeCinemaHallMovieScheduleToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success: Movie Schedule created successfully!";
    }

    /**
     * Method to remove a specific cinema hall event from the schedule
     * @param cinemaHallNumber cinema hall movie is taking place in
     * @param movieName name of the movie
     * @param date date of the movie screening
     * @param startTime start time of the movie
     * @return String value of whether operations was a success or failure and an associated message if failed
     */

    public static synchronized String removeEvent(int cinemaHallNumber, String movieName,
                                                  String date, String startTime) {
        try {
            CinemaHallMovieEvent cinemaHallMovieEvent = movieSchedule.findCinemaHallMovieEvent(movieName, date,
                startTime, cinemaHallNumber);
            movieSchedule.removeMovieEvent(cinemaHallMovieEvent);
            movieSchedule.writeCinemaHallMovieScheduleToFile();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
        return "Success: Movie Schedule removed successfully!";
    }

    /**
     * Method to remove a cinema Hall and then write that result to the file
     * @param cinemaHallNumber number of the Cinema hall to remove
     * @return String value representing of success or failure of the operation
     */

    public static synchronized String removeCinemaHall(int cinemaHallNumber) {
        try {
            theater.removeCinemaHall(cinemaHallNumber);
        } catch (CinemaHallEventNotFoundException e) {
            System.out.println("Error: Cinema Hall not found.");
        }
        return "Success: Cinema Hall removed successfully!";
    }

    /**
     * Method which runs the cinema hall add and remove ui and some basic checks to ensure that the inputs are actually
     * valid from the use
     * @param scan Scanner used to read inputs from the console
     */

    public static synchronized void cinemaHallAddRemove(Scanner scan) {
        while (true) {
            System.out.println("Please select an option:\n" +
                    "1. Create a Cinema Hall\n" +
                    "2. Delete a Cinema Hall\n" +
                    "3. Exit");
            String response = scan.nextLine();
            if (response.equals("1")) {
                int cinemaHallNumber = -1;
                int rows = -1;
                int seatsPerRow = -1;
                while (true) {
                    System.out.println("Enter cinema hall number");
                    try {
                        cinemaHallNumber = Integer.parseInt(scan.nextLine());
                        if (cinemaHallNumber < 0) {
                            System.out.println("Error: Please enter a number greater than 0.");
                            continue;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter valid numbers.");
                    }

                }
                while (true) {
                    System.out.println("Enter the number of rows in the cinema hall");
                    try {
                        rows = Integer.parseInt(scan.nextLine());
                        if (rows < 0) {
                            System.out.println("Error: Please enter a number greater than 0.");
                            continue;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter valid numbers.");
                    }

                }

                while (true) {
                    System.out.println("Enter the number of seats per row in the cinema hall");
                    try {
                        seatsPerRow = Integer.parseInt(scan.nextLine());
                        if (seatsPerRow < 0) {
                            System.out.println("Error: Please enter a number greater than 0.");
                            continue;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter valid numbers.");
                    }
                    break;
                }
                createCinemaHall(cinemaHallNumber, rows, seatsPerRow);
                System.out.println("Success: Cinema Hall created successfully!");
            }
            else if (response.equals("2")) {
                int cinemaHallNumber = -1;
                while (true) {
                    System.out.println("Enter cinema hall number");
                    try {
                        cinemaHallNumber = Integer.parseInt(scan.nextLine());
                        if (cinemaHallNumber < 0) {
                            System.out.println("Error: Please enter a number greater than 0.");
                            continue;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Please enter valid numbers.");
                    }
                    try {
                        removeCinemaHall(cinemaHallNumber);
                        System.out.println("Success: Cinema Hall removed successfully!");
                    } catch (CinemaHallEventNotFoundException e) {
                        System.out.println("Error: Cinema Hall not found.");
                    }
                    break;
                }

            }
            else if (response.equals("3")) {
                break;
            }
            else {
                System.out.println("Error: Invalid input.");
            }
        }
    }

    private synchronized String getSeatingChart(int theaterNum, String time) {
        try {
            // Find the matching movie event
            CinemaHallMovieEvent matchingEvent = null;
            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getTheaterNumber() == theaterNum && event.getStartTime().equals(time)) {
                    matchingEvent = event;
                    break;
                }
            }

            if (matchingEvent == null) {
                return "ERROR|Event not found";
            }

            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            int rows = hall.getTotalRows();
            int seatsPerRow = hall.getSeatsPerRow();

            StringBuilder seatStatus = new StringBuilder();
            ArrayList<ArrayList<Seat>> seatsArray = hall.getSeatsArray();

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < seatsPerRow; j++) {
                    Seat seat = seatsArray.get(i).get(j);
                    if (seat.isLockedOut()) {
                        seatStatus.append("L");
                    } else if (seat.isAvailable()) {
                        seatStatus.append("A");
                    } else {
                        seatStatus.append("B");
                    }

                    if (i != rows - 1 || j != seatsPerRow - 1) {
                        seatStatus.append(",");
                    }
                }
            }

            return "SUCCESS|" + rows + "|" + seatsPerRow + "|" + seatStatus.toString();

        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private synchronized String findEventTheater(String movieName, String date, String time) {
        try {
            for (CinemaHallMovieEvent event : movieSchedule.getMovieEvents()) {
                if (event.getMovieName().equals(movieName) &&
                        event.getDate().equals(date) &&
                        event.getStartTime().equals(time)) {
                    return "SUCCESS|" + event.getTheaterNumber();
                }
            }
            return "ERROR|Event not found";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|" + e.getMessage();
        }
    }
}