/**
 * AccountNotFoundException
 *
 * Exception for whenever an account cannot be accessed.
 * Mostly used during login, either if a username is not found or if username and password do not match
 *
 * @author Jade Driscoll, L27
 *
 * @version Nov. 2, 2025
 */

public class AccountNotFoundException extends RuntimeException implements CustomErrorInterface {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
