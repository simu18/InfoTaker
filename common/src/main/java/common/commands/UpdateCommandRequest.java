package common.commands;

import common.model.LabWork;

/**
 * Request to update an existing LabWork by ID.
 */
public class UpdateCommandRequest extends CommandRequest {
    private final int id;
    private final LabWork labWork;

    public UpdateCommandRequest(String login, String passHash, int id, LabWork labWork) {
        super("update", login, passHash);
        this.id = id;
        this.labWork = labWork;
    }

    public int getId() {
        return id;
    }

    public LabWork getLabWork() {
        return labWork;
    }
}