import java.util.*;

/**
 * AccountDatabaseInterface
 *
 * Interface containing methods used by AccountDatabase.java
 *
 * @author Jade Driscoll & Matthew Titzer, L27
 *
 * @version Nov. 8, 2025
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
     * Gets account based on index input
     * @param index Index in accounts of needed account
     * @return Account matching the given username and password, or blank account
     */
    public Account getAccount(int index);

    /**
     * Gets account based on a username and password input
     * @param username username of account
     * @param password password of account
     * @return Returns account if username and password match; otherwise throws an AccountNotFoundException
     */
    public Account getAccount(String username, String password) throws AccountNotFoundException;
    /**
     * Deletes an account from the AccountDatabase.
     * @param delete Account to be deleted.
     * @throws AccountNotFoundException If account is not in the database, it throws this exception.
     */
    public void deleteAccount(Account delete) throws  AccountNotFoundException;
    /**
     * Writes all accounts in the AccountDatabase to a file
     * Formatted in accordance to Account's toString method, with each account on a new line
     * @param filename Filename (including extension) to write the accounts to
     * @return Returns true if write is successful. Returns false if an error is thrown
     */
    public boolean toFile(String filename);

    /**
     * This method only calls toObject and is still in the program for legacy compatibility.
     * See documentation for toObject below.
     */
    public void writeObject();

    /**
     * This method stores the account objects in the DatabaseObjects.ser file
     * @author Matthew Titzer, L27
     */
    public void toObject();
    
    /**
     * This method accesses the account objects stored in DatabaseObjects.ser and returns them
     * @return Returns each account stored there via the account toString method
     * @author Matthew Titzer, L27
     */
    public String getObject();
}
