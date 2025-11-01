import java.util.*;
public class Account {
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
     * Getter for Username
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for Password
     * @return password
     */
    public String getPassword() {
        return password;
    }

    //: TODO create a simple getter method for reservations
    // Read the AccountTestCases program to ensure that your pass these tests

}