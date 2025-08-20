package common.commands;

/**
 * Request to retrieve all LabWork entries.
 */
public class ShowCommandRequest extends CommandRequest {
    public ShowCommandRequest(String login, String passHash) {
        super("show", login, passHash);
    }
}