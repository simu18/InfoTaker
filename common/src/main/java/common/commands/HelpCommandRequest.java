package common.commands;

import java.io.Serializable;

/**
 * Client → Server: ask for a list of supported commands and usage.
 */
public class HelpCommandRequest extends CommandRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    public HelpCommandRequest(String login, String passHash) {
        super("help", login, passHash);
    }
}
