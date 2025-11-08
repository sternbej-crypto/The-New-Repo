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
 * @version Nov. 4, 2025
 */

public class AccountDatabase implements AccountDatabaseInterface {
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

    public List<Account> getAccounts() {
        return accounts;
    }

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


    public void deleteAccount(Account delete) throws AccountNotFoundException {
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
        } catch (IOException e) { //todo: better catches
            e.printStackTrace();
            return false;
        }
    }
    //my idea was that if you wrote the objects themself to the file, you could access each individual object easier later
    //when retrieving it
    //here was my idea for a toFile method:

    public void writeObject() {
        try (FileOutputStream fos = new FileOutputStream("DatabaseObjects.ser"); //can be any file
             ObjectOutputStream out = new ObjectOutputStream(fos)) {
            for (int i = 0; i < this.accounts.size(); i++) {
                out.writeObject(this.accounts.get(i));
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
            //@author Matthew Titzer
            //This method stores the account objects in the DatabaseObjects.ser file
            public void toObject () {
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

            //@author Matthew Titzer, L27
            //This method accesses the account objects stored in DatabaseObjects.ser and gives the user
            //each account stored there via the account toString method
            public String getObject() {
                String toReturn = "";
                try (FileInputStream fis = new FileInputStream("DatabaseObjects.ser");
                     ObjectInputStream ois = new ObjectInputStream(fis);) {
                    List<Account> myAccounts = (List<Account>) ois.readObject();
                    for (int i = 0; i < myAccounts.size(); i++) {
                        toReturn = toReturn + myAccounts.get(i).toString();
                    }
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    return toReturn;
                }
            }
        }