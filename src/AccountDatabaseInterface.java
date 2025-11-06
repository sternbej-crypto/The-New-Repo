import java.util.*;

/**
 * AccountDatabaseInterface
 *
 * Interface containing methods used by AccountDatabase
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 5, 2025
 */
public interface AccountDatabaseInterface {
    /**
     * Simple getter for account list
     * @return list of accounts in AccountDatabase
     */
    public List<Account> getAccounts();
    /**
     * Checks if an account with the given credentials exists
     * @param username Username
     * @param password Password
     * @return true if the account exists, false if it does not
     */
    public boolean isLoginValid(String username, String password);
    /**
     * Gets account based on a username and password input
     * @param username Username
     * @param password Password
     * @return Account matching the given username and password, or blank account
     */
    public Account getAccount(String username, String password);
    /**
     * Deletes an account from the AccountDatabase.
     * @param delete Account to be deleted.
     * @throws AccountNotFoundException If account is not in the database, it throws this exception.
     */
    public void deleteAccount(Account delete);
    /**
     * Writes all accounts in the AccountDatabase to a file
     * Formatted in accordance to Account's toString method, with each account on a new line
     * @param filename Filename (including extension) to write the accounts to
     * @return Returns true if write is successful. Returns false if an error is thrown
     */
    public boolean toFile(String filename);
}
