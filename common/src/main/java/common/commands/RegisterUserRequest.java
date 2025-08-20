package common.commands;

/**
 * Request to register a new user.
 */
public class RegisterUserRequest extends CommandRequest {
    public RegisterUserRequest(String login, String passHash) {
        super("register", login, passHash);
    }
}