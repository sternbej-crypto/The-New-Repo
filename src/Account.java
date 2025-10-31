public class Account {
    private String username;
    private String password;
    private Reservation[] reservations;

    public Account(String username, String password, Reservation[] reservations) {
        this.username = username;
        this.password = password;
        this.reservations = reservations;
    }
    public Account() {
        username = "";
        password = "";
    }

    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }
}