package common.commands;

/**
 * Request to get minimalPoint values in descending order.
 */
public class PrintDescendingRequest extends CommandRequest {
    public PrintDescendingRequest(String login, String passHash) {
        super("print_field_descending_minimal_point", login, passHash);
    }
}