/**
 * MovieMethods
 *
 * Interface for various functions in the program
 *
 * @author Jack Sternberg, L27
 *
 * @version Nov. 10, 2025
 */
public interface MovieMethods {
    // PHASE2: Add comments for each method. Include information about parameters(if needed),
    // expected behavior, and return values.
    String getUserAccount();
    void setUserAccount(String userAccount);
    String getPassword();
    void setPassword(String password);
    void accDelete();
    int selectDay();
    String selectTime();
    void viewSeats();
    boolean bookParty();
    int getPartySize();
    void viewPricing();
    void cancel();
    void checkOut();
    void displaySeatingChart();
    boolean scheduleMovie();
    boolean pickMovie();
    boolean createAccount();
}
