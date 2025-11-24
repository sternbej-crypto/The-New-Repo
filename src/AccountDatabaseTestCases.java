import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

/**
 * Test cases for AccountDatabase class focusing on edge cases
 *
 * @author Juwon Adeyiolu & Jade Driscoll
 * @version November 9 2025
 */

public class AccountDatabaseTestCases {

    private AccountDatabase database;
    private List<Account> testAccounts;

    @BeforeEach
    public void setUp() {
        testAccounts = new ArrayList<>();
        database = new AccountDatabase(testAccounts);
    }

    @Test
    public void testEmptyDatabaseLogin() {
        assertFalse(database.isLoginValid("user", "pass"));
    }

    @Test
    public void testEmptyDatabaseGetAccount() {
        assertThrows(AccountNotFoundException.class, () -> {
            database.getAccount("user", "pass");
        });
    }

    @Test
    public void testEmptyDatabaseDelete() {
        Account testAccount = new Account("test", "test", new ArrayList<>());
        assertThrows(AccountNotFoundException.class, () -> {
            database.deleteAccount(testAccount);
        });
    }

    @Test
    public void testSingleAccountValidLogin() {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid("user1", "pass1"));
    }

    @Test
    public void testSingleAccountInvalidPassword() {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertFalse(database.isLoginValid("user1", "wrongpass"));
    }

    @Test
    public void testSingleAccountInvalidUsername() {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertFalse(database.isLoginValid("wronguser", "pass1"));
    }

    @Test
    public void testMultipleAccountsValidLogin() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());
        Account account3 = new Account("user3", "pass3", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);
        testAccounts.add(account3);

        assertTrue(database.isLoginValid("user2", "pass2"));
    }

    @Test
    public void testMultipleAccountsInvalidLogin() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);

        assertFalse(database.isLoginValid("user1", "wrongpass"));
    }

    @Test
    public void testGetAccountSuccess() throws AccountNotFoundException {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        Account result = database.getAccount("user1", "pass1");
        assertEquals(account, result);
    }

    @Test
    public void testGetAccountWrongPassword() {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertThrows(AccountNotFoundException.class, () -> {
            database.getAccount("user1", "wrongpass");
        });
    }

    @Test
    public void testGetAccountWrongUsername() {
        Account account = new Account("user1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertThrows(AccountNotFoundException.class, () -> {
            database.getAccount("wronguser", "pass1");
        });
    }

    @Test
    public void testDeleteAccountSuccess() throws AccountNotFoundException {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);

        database.deleteAccount(account1);
        assertEquals(1, testAccounts.size());
        assertFalse(testAccounts.contains(account1));
    }

    @Test
    public void testDeleteAccountNotFound() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());

        testAccounts.add(account1);

        assertThrows(AccountNotFoundException.class, () -> {
            database.deleteAccount(account2);
        });
    }

    @Test
    public void testCaseSensitiveUsername() {
        Account account = new Account("User1", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertFalse(database.isLoginValid("user1", "pass1"));
    }

    @Test
    public void testCaseSensitivePassword() {
        Account account = new Account("user1", "Pass1", new ArrayList<>());
        testAccounts.add(account);

        assertFalse(database.isLoginValid("user1", "pass1"));
    }

    @Test
    public void testEmptyUsername() {
        Account account = new Account("", "pass1", new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid("", "pass1"));
    }

    @Test
    public void testEmptyPassword() {
        Account account = new Account("user1", "", new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid("user1", ""));
    }

    @Test
    public void testBothEmptyCredentials() {
        Account account = new Account("", "", new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid("", ""));
    }

    @Test
    public void testSpecialCharactersInCredentials() {
        Account account = new Account("user!@#", "pass!@#$%", new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid("user!@#", "pass!@#$%"));
    }

    @Test
    public void testLongCredentials() {
        String longUsername = "a".repeat(1000);
        String longPassword = "b".repeat(1000);

        Account account = new Account(longUsername, longPassword, new ArrayList<>());
        testAccounts.add(account);

        assertTrue(database.isLoginValid(longUsername, longPassword));
    }

    @Test
    public void testDuplicateUsernamesDifferentPasswords() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user1", "pass2", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);

        assertTrue(database.isLoginValid("user1", "pass1"));
        assertTrue(database.isLoginValid("user1", "pass2"));
    }

    @Test
    public void testGetAccountsReturnsCorrectList() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);

        List<Account> result = database.getAccounts();
        assertEquals(2, result.size());
        assertTrue(result.contains(account1));
        assertTrue(result.contains(account2));
    }

    @Test
    public void testToFileWithEmptyDatabase() {
        assertTrue(database.toFile("test_empty.txt"));
    }

    @Test
    public void testToFileWithAccounts() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());

        testAccounts.add(account1);
        testAccounts.add(account2);

        assertTrue(database.toFile("test_accounts.txt"));
    }

    @Test
    public void testAccountsDatabaseSerialization() { //Tests database toObject and getAccount
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());
        List<Account> accounts = new ArrayList<>();
        accounts.add(account1);
        accounts.add(account2);
        AccountDatabase serDatabase = new AccountDatabase(accounts);

        serDatabase.toObject();
        Account a1FromSer = serDatabase.getAccount("user1", "pass1");
        Account a2FromSer = serDatabase.getAccount("user2", "pass2");

        assertEquals(a1FromSer, account1);
        assertEquals(a2FromSer, account2);
        assertNotEquals(a1FromSer, a2FromSer);
        assertNotEquals(account1, a2FromSer);
    }

    @Test
    public void testAccountsDatabaseInfoSerialization() {
        Account account1 = new Account("user1", "pass1", new ArrayList<>());
        Account account2 = new Account("user2", "pass2", new ArrayList<>());
        List<Account> accounts = new ArrayList<>();
        accounts.add(account1);
        accounts.add(account2);
        AccountDatabase serDatabase = new AccountDatabase(accounts);

        serDatabase.toObject();
        Account a1FromSer = serDatabase.getAccount("user1", "pass1");
        Account a2FromSer = serDatabase.getAccount("user2", "pass2");

        assertTrue (a1FromSer.getUsername().equals(account1.getUsername()));
        assertTrue (a2FromSer.getPassword().equals(account2.getPassword()));
        assertFalse (a1FromSer.getUsername().equals(account1.getPassword()));
        assertFalse (a1FromSer.getUsername().equals(a2FromSer.getUsername()));
    }
}