package client;

import client.ui.ConsoleHelper;
import common.commands.*;
import common.model.LabWork;

import java.io.*;
import java.net.Socket;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Client application: reads console commands, sends requests, and prints responses.
 */
public class ClientMain {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5566;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<String> history = new ArrayList<>();
        boolean inScript = false;

        try {
            // 1) Registration/Login
            System.out.print("Do you have an account? (y/n): ");
            String ans = sc.nextLine().trim().toLowerCase();
            String login;
            String passHash;
            if ("n".equals(ans)) {
                System.out.print("Choose login: ");
                login = sc.nextLine().trim();
                System.out.print("Choose password: ");
                passHash = hashPassword(sc.nextLine());
                CommandResponse regResp = sendAndReceive(new RegisterUserRequest(login, passHash));
                System.out.println(regResp.getMessage());
                if (!regResp.isSuccess()) return;
            }

            System.out.print("Enter login: ");
            login = sc.nextLine().trim();
            System.out.print("Enter password: ");
            passHash = hashPassword(sc.nextLine());
            CommandResponse loginResp = sendAndReceive(new LoginRequest(login, passHash));
            System.out.println(loginResp.getMessage());
            if (!loginResp.isSuccess()) return;

            // 2) REPL loop
            System.out.println("Login ok. Enter commands:");
            while (true) {
                System.out.print("> ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                // history tracking (skip history command itself)
                if (!line.startsWith("history")) {
                    history.add(line);
                    if (history.size() > 9) history.remove(0);
                }

                // dispatch
                if (line.startsWith("execute_script")) {
                    String[] parts = line.split("\\s+", 2);
                    if (inScript) {
                        System.out.println("Nested execute_script not allowed.");
                    } else if (parts.length < 2) {
                        System.out.println("Usage: execute_script <file_path>");
                    } else {
                        Path scriptPath = Paths.get(parts[1]);
                        if (!Files.exists(scriptPath)) {
                            System.out.println("File not found: " + parts[1]);
                        } else {
                            inScript = true;
                            try {
                                List<String> commands = Files.readAllLines(scriptPath);
                                for (String cmd : commands) {
                                    cmd = cmd.trim();
                                    if (cmd.isEmpty() || cmd.startsWith("#")) continue;
                                    System.out.println("> " + cmd);
                                    processCommand(cmd, history, login, passHash, sc);
                                }
                            } catch (IOException e) {
                                System.out.println("Error reading script: " + e.getMessage());
                            } finally {
                                inScript = false;
                            }
                        }
                    }
                } else {
                    processCommand(line, history, login, passHash, sc);
                }
            }
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
        }
    }

    /** Processes a single command line. */
    private static void processCommand(String line,
                                       List<String> history,
                                       String login,
                                       String passHash,
                                       Scanner sc) {
        String[] parts = line.split("\\s+", 2);
        String cmd = parts[0];
        CommandRequest req = null;

        switch (cmd) {
            case "history":
                System.out.println("Last " + history.size() + " commands:");
                for (String h : history) {
                    System.out.println("  " + h);
                }
                return;

            case "help":
                req = new HelpCommandRequest(login, passHash);
                break;

            case "add":
                LabWork lw = ConsoleHelper.promptForLabWork(sc, login);
                req = new AddCommandRequest(login, passHash, lw);
                break;

            case "update":
                if (parts.length < 2) {
                    System.out.println("Usage: update <id>");
                    return;
                }
                try {
                    int id = Integer.parseInt(parts[1]);
                    LabWork upd = ConsoleHelper.promptForLabWork(sc, login);
                    req = new UpdateCommandRequest(login, passHash, id, upd);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid id format.");
                    return;
                }
                break;

            case "remove_by_id":
                if (parts.length < 2) {
                    System.out.println("Usage: remove_by_id <id>");
                    return;
                }
                try {
                    int rid = Integer.parseInt(parts[1]);
                    req = new RemoveByIdRequest(login, passHash, rid);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid id format.");
                    return;
                }
                break;

            case "remove_lower":
                LabWork cmp = ConsoleHelper.promptForLabWork(sc, login);
                req = new RemoveLowerRequest(login, passHash, cmp);
                break;

            case "show":
                req = new ShowCommandRequest(login, passHash);
                break;

            case "filter_starts_with_name":
                if (parts.length < 2) {
                    System.out.println("Usage: filter_starts_with_name <prefix>");
                    return;
                }
                req = new FilterByNameRequest(login, passHash, parts[1]);
                break;

            case "average_of_minimal_point":
                req = new AverageRequest(login, passHash);
                break;

            case "print_field_descending_minimal_point":
                req = new PrintDescendingRequest(login, passHash);
                break;

            case "exit":
                System.out.println("Goodbye.");
                System.exit(0);
                return;

            default:
                System.out.println("Unknown command. Type 'help' for list of commands.");
                return;
        }

        // send & handle response
        CommandResponse resp = sendAndReceive(req);
        if (resp.getPayload() != null) {
            for (LabWork w : resp.getPayload()) {
                System.out.println(w);
            }
        } else {
            System.out.println(resp.getMessage());
        }
    }

    /** Sends a request and waits for the response on the same socket. */
    private static CommandResponse sendAndReceive(CommandRequest request) {
        System.out.println("[CLIENT] Connecting to server on " + SERVER_HOST + ":" + SERVER_PORT + "…");
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            System.out.println("[CLIENT] Sending request: " + request.getCommandName());
            out.writeObject(request);
            out.flush();

            System.out.println("[CLIENT] Awaiting response…");
            CommandResponse resp = (CommandResponse) in.readObject();
            System.out.println("[CLIENT] Received response: success=" + resp.isSuccess());
            return resp;

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return new CommandResponse(false, "Communication error: " + e.getMessage(), null);
        }
    }

    /** Hashes a password using SHA-224. */
    private static String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-224");
            byte[] hash = md.digest(raw.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
