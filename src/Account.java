public class Account {
    private String username;
    private String password;
    private Seat[] reservations;

    public Account(String username, String password, Seat[] reservations) {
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