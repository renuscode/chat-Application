package chatapppack;

import server.ChatServer;

public class ServerController {

    private static Thread serverThread;

    public static void startServer() {

        if(!ChatServer.isRunning()) {

            serverThread =
                    new Thread(() -> {

                        ChatServer.startServer();

                    });

            serverThread.start();

        }

    }

    public static void stopServer() {

        ChatServer.stopServer();

    }

}