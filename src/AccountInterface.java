import java.util.*;

/**
 * AccountInterface
 *
 * Methods used in Account.java
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 5, 2025
 */
public interface AccountInterface {

    /**
     * Getter for Account Username
     * @return username
     */
    public String getUsername();
    /**
     * Getter for Account Password
     * @return password
     */
    public String getPassword();
    /**
     * Simple getter for an account's reservations
     * @return a Seat List containing all of an account's reserved seats
     */
    public List<Reservation> getReservations();

    /**
     * toString getter for reservations
     * @return a String representation of all reservations
     * associated with an account
     */
    public String viewMyReservations();

    /**
     * Getter for if an Account has admin privileges
     * @return True for admin, false if not
     */
    public boolean isAdmin();

    /**
     * Setter method for username
     * @param username New Username
     */
    public void setUsername(String username);
    /**
     * Setter method for password
     * @param password New Password
     */
    public void setPassword(String password);

    /**
     * Setter method for list of reservations
     * @param reservations New list of reservations
     */
    public void setReservations(List<Reservation> reservations);
    /**
     * Setter method for admin privileges
     * @param admin True for admin, false for user
     */
    public void setAdmin(boolean admin);
    /**
     * Converts Account to String
     * @return [username]|[password]|[reservation1Seat];[r2Seat];...;|
     */
    public String toString();
}
