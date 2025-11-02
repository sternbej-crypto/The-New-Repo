import java.util.*;

// TODO: JavaDoc


public class AccountDatabase {
    private List<Account> accounts;

    /**
     * Constructor with parameter to add accounts
     * @param accounts
     */
    public AccountDatabase(List<Account> accounts) {
        this.accounts = accounts;
    }

    /**
     * Default constructor, initiates no accounts
     */
    public AccountDatabase() {
        this.accounts = new ArrayList<>();
    }

    /**
     * Simple getter for account list
     * @return list of accounts in AccountDatabase
     */
    public List<Account> getAccounts() {
        return accounts;
    }

    /**
     * Checks if an account with the given credentials exists
     * @param username
     * @param password
     * @return true if the account exists, false if it does not
     */
    public boolean isLoginValid(String username, String password) {
        //Returns true if username and password match existing account
        //todo: possibly return index for existing account and -1 if not found
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                if (accounts.get(i).getPassword().equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Gets account based on a username and password input
     * @param username
     * @param password
     * @return Account matching the given username and password, or blank account
     */
    public Account getAccount(String username, String password) {
        //returns the account with the given username and password
        //if no account exists, returns blank (new) account
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                if (accounts.get(i).getPassword().equals(password)) {
                    return accounts.get(i);
                }
            }
        }
        return new Account(); //todo: possibly create AccountNotFoundException
    }
}