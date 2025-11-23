import java.io.*;
import java.net.*;
import java.util.ArrayList;

// TODO: Add Java docs and comments explaining some of the code

public class MovieTheaterServer implements Runnable {
    private Socket socket;
    private static AccountDatabase accountDatabase;
    private static CinemaHallMovieSchedule movieSchedule;
    private static Theater theater;

    public MovieTheaterServer(Socket socket) {
        this.socket = socket;
    }

    public static void main(String[] args) {
        accountDatabase = new AccountDatabase("accounts.txt");
        ArrayList<CinemaHallMovieEvent> events = new ArrayList<>();
        movieSchedule = new CinemaHallMovieSchedule(events, new File("schedule.txt"));

        try {
            ServerSocket serverSocket = new ServerSocket(4443);
            System.out.println("Server started on port 4443");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected");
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
                    String response = reserveSeat(username, row, seatNum, theaterNum, time, price);
                    pw.println(response);
                    pw.flush();
                } else if (command.equals("CANCEL_RESERVATION")) {
                    String username = parts[1];
                    int index = Integer.parseInt(parts[2]);
                    String response = cancelReservation(username, index);
                    pw.println(response);
                    pw.flush();
                }
            }

            br.close();
            pw.close();
            socket.close();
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

            Object reservationsObj = account.getReservations();
            if (reservationsObj instanceof java.util.List) {
                ((java.util.List<Reservation>) reservationsObj).add(reservation);
            }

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

            CinemaHallReservations hall = matchingEvent.getCinemaHallReservations();
            hall.cancelBooking(toCancel.getSeat().getRow(), toCancel.getSeat().getSeatNumber());

            if (reservationsObj instanceof java.util.List) {
                ((java.util.List<Reservation>) reservationsObj).remove(index);
            }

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
     * Method to create a new theater object
     * @param theaterName name of the theater to create
     * @return String value which represents the status of the command and the associated message with it
     */

    public static synchronized String createTheater(String theaterName) {
        try {
            // Check to prevent the user from overriding the current theater
            if(theater != null) {
                return "ERROR|The theater already exists.";
            }
            // Performs theater creation with synchronized access
            theater = new Theater(theaterName);
            theater.writeTheaterToFile();
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
        return "SUCCESS|" + theaterName + " created successfully!";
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
            return "ERROR|" + e.getMessage();
        }
        return "SUCCESS|" + theaterRoomNumber + " created successfully!";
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
            return "ERROR|" + e.getMessage();
        }
        return "SUCCESS|" + theaterRoomNumber + " deleted successfully!";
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
            movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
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
            movieSchedule.writeCinemaHallMovieScheduleToFile();  // Save the updated schedule to file
        } catch (IllegalArgumentException e) {
            return "ERROR|" + e.getMessage();  // If the closing hours are invalid
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();  // Handle any other exceptions
        }
        return "SUCCESS|Closing hours set to " + closingHours + " successfully!";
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
                return "ERROR|Movie schedule already exists.";
            }
            movieSchedule = new CinemaHallMovieSchedule();
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
        return "SUCCESS|Movie Schedule created successfully!";
    }
}