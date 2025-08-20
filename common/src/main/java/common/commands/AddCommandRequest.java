package common.commands;

import common.model.LabWork;

/**
 * Request to add a new LabWork.
 */
public class AddCommandRequest extends CommandRequest {
    private final LabWork labWork;

    public AddCommandRequest(String login, String passHash, LabWork labWork) {
        super("add", login, passHash);
        this.labWork = labWork;
    }

    public LabWork getLabWork() {
        return labWork;
    }
}