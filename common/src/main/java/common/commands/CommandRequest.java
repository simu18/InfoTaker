package common.commands;

import java.io.Serializable;

/**
 * Base class for all command requests sent from client to server.
 */
public abstract class CommandRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String commandName;
    private final String login;
    private final String passHash;

    /**
     * @param commandName the name of the command (e.g., "add", "show")
     * @param login       the user login
     * @param passHash    the SHA-224 hash of the user's password
     */
    protected CommandRequest(String commandName, String login, String passHash) {
        this.commandName = commandName;
        this.login = login;
        this.passHash = passHash;
    }

    public String getCommandName() {
        return commandName;
    }

    public String getLogin() {
        return login;
    }

    public String getPassHash() {
        return passHash;
    }
}