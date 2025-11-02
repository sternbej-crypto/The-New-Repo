import java.util.*;
public class Account implements AccountMethods{
    private String username;
    private String password;
    private List<Seat> reservations;

    /**
     * Make an account with given username, password, and reservations
     * @param username
     * @param password
     * @param reservations
     */
    public Account(String username, String password, List<Seat> reservations) {
        this.username = username;
        this.password = password;
        this.reservations = reservations;
    }

    /**
     * Default constructor with blank username and password
     */
    public Account() {
        username = "";
        password = "";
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
    public List<Seat> getReservations() {
        return reservations;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Converts Account to String
     * @return [username]|[password]|[reservation1Seat],[reservation1Time];[r2Seat],[r2Time];...;|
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