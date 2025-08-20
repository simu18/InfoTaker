package common.commands;

/**
 * Request to authenticate an existing user.
 */
public class LoginRequest extends CommandRequest {
    public LoginRequest(String login, String passHash) {
        super("login", login, passHash);
    }
}