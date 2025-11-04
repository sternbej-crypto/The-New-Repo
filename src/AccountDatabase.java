import java.util.*;
import java.io.*;

/**
 * AccountDatabase Class
 *
 * This class holds a list of Accounts to be managed by the server.
 * It includes methods to lookup and log into different accounts.
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 2, 2025
 */

public class AccountDatabase implements Serializable {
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
     * Creates AccountDatabase from file generated in toFile
     * If an error is caught, creates a new (blank) AccountDatabase
     * @param file File to read from
     */
    public AccountDatabase(String file) {
        try {
            FileReader fr = new FileReader(file);
            BufferedReader bfr = new BufferedReader(fr);
            List<Account> accounts = new ArrayList<>();
            while (true) {
                String line = bfr.readLine();
                if (line == null) {
                    break;
                }
                accounts.add(new Account(line));
            }
            this.accounts = accounts;
        } catch (FileNotFoundException e) { //todo: implement better catches
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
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
    public Account getAccount(String username, String password) throws AccountNotFoundException {
        //returns the account with the given username and password
        //if no account exists, returns blank (new) account
        boolean userFound = false;
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                userFound = true;
                if (accounts.get(i).getPassword().equals(password)) {
                    return accounts.get(i);
                }
            }
        }
        if (userFound) {
            throw new AccountNotFoundException("Error: Incorrect Password");
        } else {
            throw new AccountNotFoundException("Error: Account Not Found");
        }
    }

    /**
     * Deletes an account from the AccountDatabase.
     * @param delete Account to be deleted.
     * @throws AccountNotFoundException If account is not in the database, it throws this exception.
     */
    public void deleteAccount(Account delete) throws AccountNotFoundException {
        if (!accounts.contains(delete)) {
            throw new AccountNotFoundException("Error: Account Not Found");
        }
        accounts.remove(accounts.indexOf(delete));
    }

    /**
     * Writes all accounts in the AccountDatabase to a file
     * Formatted in accordance to Account's toString method, with each account on a new line
     * @param filename Filename (including extension) to write the accounts to
     * @return Returns true if write is successful. Returns false if an error is thrown
     */
    public boolean toFile(String filename) {
        try (FileOutputStream fos = new FileOutputStream(filename); PrintWriter pw = new PrintWriter(fos)){
            for (Account account : accounts) {
                pw.println(account.toString());
            }
            return true;
        } catch (IOException e) { //todo: better catches
            e.printStackTrace();
            return false;
        }
    }
//@ author Matthew Titzer
// This method takes the list of accounts and writes the to the object file, so that it
// can be accessed later
    public void writeObject() {
        try {
            File f = new File("DatabaseObjects.ser");
            FileReader fr = new FileReader(f);
            FileOutputStream fos = new FileOutputStream("DatabaseObjects.ser");
            ObjectOutputStream out = new ObjectOutputStream(fos);
            for (int i = 0; i < this.accounts.size(); i++) {
                out.writeObject(this.accounts.get(i));
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            //tentative;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //@ author Matthew Titzer
    //This method accesses the account objects stored in DatabaseObjects.ser and gives the user
    //each account stored there via the account toString method
    public String getObject() {
        String toReturn = "";
        try (FileInputStream fis = new FileInputStream("DatabaseObjects.ser");
             ObjectInputStream ois = new ObjectInputStream(fis);) {
            for (int i = 0; i < this.accounts.size(); i++) {
                Account myAccount = (Account) ois.readObject();
                toReturn = toReturn + myAccount.toString();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return toReturn;
        }
    }// TODO: find/write JUnit test case to test to see if a/the correct accounts are
    //TODO: written back to the user when both these methods are called

}