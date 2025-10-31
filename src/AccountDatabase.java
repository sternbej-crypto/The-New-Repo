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