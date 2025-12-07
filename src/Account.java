import java.io.Serializable;
import java.util.*;

/**
 * Account Class
 *
 * Class to hold Account information
 *
 * Each account has a username and password (both Strings) and reservations (Seat List)
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 5, 2025
 */

public class Account implements AccountInterface, Serializable {

    private String username;
    private String password;
    private List<Reservation> reservations;
    private boolean admin;

    /**
     * Make an account with given username, password, and reservations
     * @param username Username of account
     * @param password Password of account
     * @param reservations Seats to be reserved by account
     */
    public Account(String username, String password, List<Reservation> reservations) {
        this.username = username;
        this.password = password;
        this.reservations = reservations;
        admin = false;
    }

    public Account(String username, String password, List<Reservation> reservations, boolean admin) {
        this.username = username;
        this.password = password;
        this.reservations = reservations;
        this.admin = admin;
    }

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
        this.reservations = new ArrayList<>();
        this.admin = false;
    }

    /**
     * Default constructor with blank username and password
     */
    public Account() {
        username = "";
        password = "";
    }

    /**
     * Constructor to create an account from a line of text
     * To be used in tandem with AccountDatabase's toFile method and File constructor
     * @param line Line of text to generate account from
     */
    public Account(String line, Theater theater) {
        try {
            String[] parts = line.split("\\|");

            if (parts.length < 2) {
                this.username = "";
                this.password = "";
                this.reservations = new ArrayList<>();
                return;
            }

            this.username = parts[0];
            this.password = parts[1];
            this.reservations = new ArrayList<>();

            // Parse reservations if they exist
            if (parts.length > 2 && theater != null) {
                String reservationData = parts[2];
                if (!reservationData.isEmpty()) {
                    // Split individual reservations
                    String[] reservationStrings = reservationData.split(";");

                    // Each reservation has 5 fields: row;seat;time;theater;price
                    for (int i = 0; i < reservationStrings.length; i += 5) {
                        if (i + 4 < reservationStrings.length) {
                            try {
                                String row = reservationStrings[i];
                                int seatNumber = Integer.parseInt(reservationStrings[i + 1]);
                                String time = reservationStrings[i + 2];
                                int theaterRoom = Integer.parseInt(reservationStrings[i + 3]);
                                double price = Double.parseDouble(reservationStrings[i + 4]);

                                // Try to find the cinema hall
                                CinemaHall cinema = theater.findCinemaHall(theaterRoom);

                                // Create the seat
                                int rowIndex = 0;
                                for (int j = 0; j < row.length(); j++) {
                                    char rowLetter = row.toUpperCase().charAt(j);
                                    rowIndex = rowIndex * 26 + (rowLetter - 'A' + 1);
                                }
                                rowIndex = rowIndex - 1;

                                Seat seat = new Seat(row, rowIndex, seatNumber, theaterRoom);
                                Reservation reservation = new Reservation(seat, time, price);
                                this.reservations.add(reservation);
                            } catch (Exception e) {
                                System.err.println("Error parsing reservation: " + e.getMessage());
                                // Skip this reservation
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing account line: " + e.getMessage());
            this.username = "";
            this.password = "";
            this.reservations = new ArrayList<>();
        }
    }


    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public String viewMyReservations() {
        String toReturn = "";
        if (reservations == null || reservations.size() == 0) {
            toReturn = toReturn + "You have no current reservations!";
            return toReturn;
        }
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i) != null) {
                toReturn = toReturn + reservations.get(i).toString();
                if (i != reservations.size() - 1) {
                    toReturn = toReturn + "\n";
                }
            }
        }
        return toReturn;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public String toString() {
        String s = username + "|" + password + "|";
        for (int i = 0; i < reservations.size(); i++) {
            s += reservations.get(i).toString() + ";";
            if (i == reservations.size() - 1) {
                s += "|";
            }
        }
        return s;
    }
}
