package common.commands;

/**
 * Request to filter LabWork entries by name prefix.
 */
public class FilterByNameRequest extends CommandRequest {
    private final String prefix;

    public FilterByNameRequest(String login, String passHash, String prefix) {
        super("filter_starts_with_name", login, passHash);
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}