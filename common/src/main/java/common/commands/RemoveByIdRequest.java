package common.commands;

/**
 * Request to remove a LabWork by ID.
 */
public class RemoveByIdRequest extends CommandRequest {
    private final int id;

    public RemoveByIdRequest(String login, String passHash, int id) {
        super("remove_by_id", login, passHash);
        this.id = id;
    }

    public int getId() {
        return id;
    }
}