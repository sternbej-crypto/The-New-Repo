import java.util.*;
public class AccountDatabase {
    private List<Account> accounts;

    public AccountDatabase(List<Account> accounts) {
        this.accounts = accounts;
    }

    public AccountDatabase() {
        this.accounts = new ArrayList<>();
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