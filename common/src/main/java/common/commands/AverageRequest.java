package common.commands;

/**
 * Request to compute average of minimalPoint.
 */
public class AverageRequest extends CommandRequest {
    public AverageRequest(String login, String passHash) {
        super("average_of_minimal_point", login, passHash);
    }
}