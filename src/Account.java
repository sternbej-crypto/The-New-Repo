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
 * @version Nov. 4, 2025
 */

public class Account implements MovieMethods {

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
                //todo: read seat from file and add to reservations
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

    /**
     * Getter for Account Username
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for Account Password
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Simple getter for an account's reservations
     * @return a Seat List containing all of an account's reserved seats
     */
    public List<Reservation> getReservations() {
        return reservations;
    }

    /**
     * Getter for if an Account has admin privileges
     * @return True for admin, false if not
     */
    public boolean isAdmin() {
        return admin;
    }

    /**
     * Setter method for password
     * @param password New Password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Setter method for username
     * @param username New Username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Setter method for admin privileges
     * @param admin True for admin, false for user
     */
    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    /**
     * Converts Account to String
     * @return [username]|[password]|[reservation1Seat];[r2Seat];...;|
     */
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