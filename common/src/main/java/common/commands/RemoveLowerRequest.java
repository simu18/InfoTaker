package common.commands;

import common.model.LabWork;

/**
 * Request to remove all LabWork entries lower than the given one.
 */
public class RemoveLowerRequest extends CommandRequest {
    private final LabWork comparison;

    public RemoveLowerRequest(String login, String passHash, LabWork comparison) {
        super("remove_lower", login, passHash);
        this.comparison = comparison;
    }

    public LabWork getComparison() {
        return comparison;
    }
}
