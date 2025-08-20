package server;

import common.commands.*;
import common.model.LabWork;
import common.model.Coordinates;
import common.model.Difficulty;
import common.model.Person;
import common.model.Location;
import server.dao.UserDao;
import server.dao.LabWorkDao;
import server.util.DbUtil;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerMain {
    private static final Logger logger = Logger.getLogger(ServerMain.class.getName());

    public static void main(String[] args) throws Exception {
        // configure these appropriately
        String dbUser = "<user>";
        String dbPassword = "<password>";

        //DataSource ds = DbUtil.buildDataSource("pg", 5432, "studs", dbUser, dbPassword);
        //DataSource ds = DbUtil.buildDataSource("localhost", 15432, "studs", dbUser, dbPassword);
        DataSource ds = DbUtil.buildDataSource(
                "localhost",    // local Postgres
                5432,           // default Postgres port
                "studs",        // your local database
                "s407793",      // your local Postgres user
                "0909"
        );

        UserDao userDao = new UserDao(ds);
        LabWorkDao lwDao = new LabWorkDao(ds);

        ConcurrentSkipListSet<LabWork> inMemorySet = new ConcurrentSkipListSet<>(Comparator.comparing(LabWork::getId));
        List<LabWork> all = lwDao.selectAllLabWorks();
        inMemorySet.addAll(all);
        logger.info("Loaded " + all.size() + " LabWork items from DB");

        ExecutorService requestPool = Executors.newFixedThreadPool(10);
        ExecutorService responsePool = Executors.newFixedThreadPool(10);

        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.bind(new InetSocketAddress(5566));
        serverChannel.configureBlocking(true);

        Thread acceptThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    SocketChannel client = serverChannel.accept();
                    logger.info("Accepted connection from " + client.getRemoteAddress());
                    requestPool.submit(() -> handleClient(client, userDao, lwDao, inMemorySet, responsePool));
                } catch (IOException e) {
                    logger.log(Level.WARNING, "Accept failed", e);
                }
            }
        });
        acceptThread.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down server");
            acceptThread.interrupt();
            requestPool.shutdown();
            responsePool.shutdown();
            try { serverChannel.close(); } catch (IOException ignore) {}
        }));
    }

    private static void handleClient(
            SocketChannel client,
            UserDao userDao,
            LabWorkDao lwDao,
            ConcurrentSkipListSet<LabWork> inMemorySet,
            ExecutorService responsePool) {
        try (ObjectInputStream in = new ObjectInputStream(client.socket().getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(client.socket().getOutputStream())) {

            CommandRequest req = (CommandRequest) in.readObject();
            String cmd = req.getCommandName();
            String login = req.getLogin();
            String passHash = req.getPassHash();

            CommandResponse response;
            // Registration
            if (req instanceof RegisterUserRequest) {
                boolean ok = userDao.registerUser(login, passHash);
                response = new CommandResponse(ok,
                        ok ? "Registration successful" : "Login already exists",
                        null);
                sendResponse(out, response);
                return;
            }
            // Login
            if (req instanceof LoginRequest) {
                Optional<String> stored = userDao.getPasswordHashByLogin(login);
                boolean success = stored.isPresent() && stored.get().equals(passHash);
                response = new CommandResponse(success,
                        success ? "Login OK" : "Login failed",
                        null);
                sendResponse(out, response);
                return;
            }
            // Authenticate
            Optional<String> storedHash = userDao.getPasswordHashByLogin(login);
            if (storedHash.isEmpty() || !storedHash.get().equals(passHash)) {
                response = new CommandResponse(false, "Authentication failed", null);
                sendResponse(out, response);
                return;
            }
            int userId = userDao.getUserIdByLogin(login).orElseThrow();


            // Process commands
            switch (cmd) {
                case "add": {
                    LabWork lw = ((AddCommandRequest) req).getLabWork();
                    try {
                        int newId = lwDao.insertLabWork(lw, userId);
                        inMemorySet.add(new LabWork(newId, lw.getName(), lw.getCoordinates(),
                                LocalDate.now(), lw.getMinimalPoint(), lw.getAveragePoint(),
                                lw.getDifficulty(), lw.getAuthor(), login));
                        response = new CommandResponse(true, "Added with ID " + newId, null);
                    } catch (SQLException e) {
                        response = new CommandResponse(false, "DB error: " + e.getMessage(), null);
                    }
                    break;
                }
                case "update": {
                    UpdateCommandRequest uReq = (UpdateCommandRequest) req;
                    LabWork lw = uReq.getLabWork();
                    lw = new LabWork(uReq.getId(), lw.getName(), lw.getCoordinates(),
                            lw.getCreationDate(), lw.getMinimalPoint(), lw.getAveragePoint(),
                            lw.getDifficulty(), lw.getAuthor(), login);
                    try {
                        boolean updated = lwDao.updateLabWork(lw, userId);
                        if (updated) {
                            inMemorySet.removeIf(x -> x.getId() == uReq.getId());
                            inMemorySet.add(lw);
                            response = new CommandResponse(true, "Updated successfully", null);
                        } else {
                            response = new CommandResponse(false, "Update failed", null);
                        }
                    } catch (SecurityException se) {
                        response = new CommandResponse(false, "Not authorized", null);
                    } catch (SQLException e) {
                        response = new CommandResponse(false, "DB error: " + e.getMessage(), null);
                    }
                    break;
                }
                case "remove_by_id": {
                    int id = ((RemoveByIdRequest) req).getId();
                    try {
                        boolean deleted = lwDao.deleteLabWorkById(id, userId);
                        if (deleted) {
                            inMemorySet.removeIf(x -> x.getId() == id);
                            response = new CommandResponse(true, "Removed", null);
                        } else {
                            response = new CommandResponse(false, "Remove failed", null);
                        }
                    } catch (SQLException e) {
                        response = new CommandResponse(false, "DB error: " + e.getMessage(), null);
                    }
                    break;
                }
                case "remove_lower": {
                    LabWork cmp = ((RemoveLowerRequest) req).getComparison();
                    List<LabWork> toRemove = inMemorySet.stream()
                            .filter(x -> x.getId() != 0)
                            .filter(x -> x.compareTo(cmp) < 0 && x.getOwnerLogin().equals(login))
                            .toList();
                    int count = 0;
                    for (LabWork lw : toRemove) {
                        try {
                            if (lwDao.deleteLabWorkById(lw.getId(), userId)) {
                                inMemorySet.remove(lw);
                                count++;
                            }
                        } catch (SQLException ignore) {}
                    }
                    response = new CommandResponse(true, "Removed " + count + " items", null);
                    break;
                }
                case "show": {
                    List<LabWork> list = inMemorySet.stream()
                            .sorted(Comparator.comparing(LabWork::getName))
                            .toList();
                    response = new CommandResponse(true, "OK", list);
                    break;
                }
                case "filter_starts_with_name": {
                    String prefix = ((FilterByNameRequest) req).getPrefix();
                    List<LabWork> list = inMemorySet.stream()
                            .filter(x -> x.getName().startsWith(prefix))
                            .toList();
                    response = new CommandResponse(true, "Filtered", list);
                    break;
                }
                case "average_of_minimal_point": {
                    double avg = inMemorySet.stream()
                            .mapToDouble(LabWork::getMinimalPoint)
                            .average()
                            .orElse(0d);
                    response = new CommandResponse(true, "Average minimalPoint = " + avg, null);
                    break;
                }
                case "print_field_descending_minimal_point": {
                    List<Double> list = inMemorySet.stream()
                            .map(LabWork::getMinimalPoint)
                            .sorted(Comparator.reverseOrder())
                            .toList();
                    response = new CommandResponse(true, "Descending minimalPoint values", null);
                    break;
                }

                case "help":
                    // List all commands and brief usage:
                    String helpText = String.join("\n",
                            "Available commands:",
                            "  help                                  : Show this help message",
                            "  history                               : Show last 9 commands (client-side)",
                            "  execute_script <file_path>           : Read and execute commands from file",
                            "  register                             : Register a new user",
                            "  login                                : Log in",
                            "  add                                  : Add a new LabWork",
                            "  update <id>                          : Update LabWork with given id",
                            "  remove_by_id <id>                    : Remove LabWork by id",
                            "  remove_lower                         : Remove all LabWorks lower than given",
                            "  show                                 : Show all LabWorks",
                            "  add_if_max                           : Add if minimalPoint is max",
                            "  add_if_min                           : Add if minimalPoint is min",
                            "  filter_starts_with_name <prefix>     : Filter by name prefix",
                            "  average_of_minimal_point             : Compute average minimalPoint",
                            "  print_field_descending_minimal_point : List minimalPoint descending",
                            "  exit                                 : Exit the client"
                    );
                    response = new CommandResponse(true, helpText, null);
                    break;

                default:
                    response = new CommandResponse(false, "Unknown command", null);
            }

            sendResponse(out, response);

        } catch (IOException | ClassNotFoundException | SQLException e) {
            logger.log(Level.WARNING, "Error handling client: " + e.getMessage(), e);
            try { client.close(); } catch (IOException ignore) {}
        }
    }

    private static void sendResponse(ObjectOutputStream out, CommandResponse resp) throws IOException {
        out.writeObject(resp);
        out.flush();
    }
}


