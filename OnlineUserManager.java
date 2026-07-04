package chatapppack;

import java.io.PrintWriter;
import java.util.concurrent.ConcurrentHashMap;

public class OnlineUserManager {

    private static ConcurrentHashMap<String, PrintWriter> users =
            new ConcurrentHashMap<>();

    public static void addUser(String username,
                               PrintWriter out) {

        users.put(username, out);
    }

    public static void removeUser(String username) {

        users.remove(username);
    }

    public static ConcurrentHashMap<String, PrintWriter> getUsers() {

        return users;
    }
}