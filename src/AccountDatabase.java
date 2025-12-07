import java.util.*;
import java.io.*;

/**
 * AccountDatabase Class
 *
 * This class holds a list of Accounts to be managed by the server.
 * It includes methods to lookup and log into different accounts.
 *
 * @author Jade Driscoll & Matthew Titzer, L27
 *
 * @version Nov. 4, 2025
 */

public class AccountDatabase implements AccountDatabaseInterface, Serializable {
    private List<Account> accounts;

    /**
     * Constructor with parameter to add accounts
     *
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
     *
     * @param file File to read from
     */
    public AccountDatabase(String file, Theater theater) {
        List<Account> accs = new ArrayList<>();
        try {
            FileReader fr = new FileReader(file);
            BufferedReader bfr = new BufferedReader(fr);
            while (true) {
                String line = bfr.readLine();
                if (line == null) {
                    break;
                }
                accs.add(new Account(line, theater)); // Pass theater to constructor
            }
            bfr.close();
        } catch (FileNotFoundException e) {
            // If file doesn't exist, create empty database
            System.out.println("Accounts file not found, creating new database.");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            this.accounts = accs;
        }
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public boolean isLoginValid(String username, String password) {
        //Returns true if username and password match existing account
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                if (accounts.get(i).getPassword().equals(password)) {
                    return true;
                }
            }
        }
        return false;
    }


    public synchronized Account getAccount(String username, String password) throws AccountNotFoundException {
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
     * username-only getAccount method to be used by server
     * @param username Username of account
     * @return returns account
     */
    public synchronized Account getAccount(String username) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getUsername().equals(username)) {
                return accounts.get(i);
            }
        }
        throw new AccountNotFoundException("Error: Account Not Found");
    }

    public synchronized Account getAccount(int index) {
        if ((index >= accounts.size()) || index < 0) {
            return null;
        }
        return accounts.get(index);
    }


    public synchronized void deleteAccount(Account delete) throws AccountNotFoundException {
        if (!accounts.contains(delete)) {
            throw new AccountNotFoundException("Error: Account Not Found");
        }
        accounts.remove(accounts.indexOf(delete));
    }

    public boolean toFile(String filename) {
        try (FileOutputStream fos = new FileOutputStream(filename); PrintWriter pw = new PrintWriter(fos)) {
            for (Account account : accounts) {
                pw.println(account.toString());
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Method to write the list of account objects to the database file
     * (DatabaseObjects.ser) to save over time
     */
    public void toObject() {
        try (FileOutputStream fos = new FileOutputStream("DatabaseObjects.ser"); //can be any file
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            out.writeObject(this.accounts);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            //tentative;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to implement Serialization to Account objects.
     * Verifies that user has access to account(via username
     * and password), then, if true, returns the account object
     * associated with that user.
     * @param username Username of account
     * @param password Password of account
     * @return Account associated with the specified username
     * and password
     */
    public Account getObject(String username, String password) throws AccountNotFoundException {
        Account toReturn;
        try (FileInputStream fis = new FileInputStream("DatabaseObjects.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            List<Account> myAccounts = (List<Account>) ois.readObject();
            boolean userFound = false;
            for (int i = 0; i < myAccounts.size(); i++) {
                if (myAccounts.get(i).getUsername().equals(username)) {
                    userFound = true;
                    if (myAccounts.get(i).getPassword().equals(password)) {
                        toReturn = myAccounts.get(i);
                        return toReturn;
                    } else {
                        throw new AccountNotFoundException("Error: Incorrect Password");
                    }
                }
            }
            throw new AccountNotFoundException("Error: Account Not Found");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            throw new AccountNotFoundException("Error: Account Not Found");
        } catch (Exception e) {
            e.printStackTrace();
            throw new AccountNotFoundException("Error: Account Not Found");
        }
    }
}
