public interface MovieInterface {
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
