package common.commands;

import java.io.Serializable;
import java.util.List;
import common.model.LabWork;

/**
 * Response object returned from server to client.
 */
public class CommandResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final List<LabWork> payload;

    public CommandResponse(boolean success, String message, List<LabWork> payload) {
        this.success = success;
        this.message = message;
        this.payload = payload;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<LabWork> getPayload() {
        return payload;
    }
}
