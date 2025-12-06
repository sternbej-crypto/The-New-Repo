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
    public Account(String line) {
        try {
            int userIndex = line.indexOf("|");
            String username = line.substring(0, userIndex);
            String temp = line.substring(userIndex + 1);
            int passwordIndex = temp.indexOf("|");
            String password = temp.substring(0, passwordIndex);
            List<Reservation> reservations = new ArrayList<>();
            while (true) {
                temp = temp.substring(temp.indexOf("|") + 1);
                if (temp.indexOf("|") == temp.length() - 1) {
                    break;
                }
            }
            this.username = username;
            this.password = password;
            this.reservations = reservations;
        } catch (Exception e) {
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
