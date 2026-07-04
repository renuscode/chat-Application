package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

import javax.swing.JOptionPane;

public class ChatClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String username;

    public ChatClient(String host,
                      int port,
                      String username,
                      Consumer<String> messageHandler) {

        this.username = username;

        try {

            socket = new Socket(host, port);

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(),
                    true);

            // Send username to server
            out.println(username);

            System.out.println(
                    "Connected to Server : "
                            + host + ":" + port);

            Thread receiverThread =
                    new Thread(() -> {

                        try {

                            String msg;

                            while ((msg = in.readLine()) != null) {

                                messageHandler.accept(msg);

                            }

                        }
                        catch (IOException e) {

                            messageHandler.accept(
                                    "*** Server Connection Lost ***");

                        }

                    });

            receiverThread.setDaemon(true);
            receiverThread.start();

        }
        catch (IOException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Unable to connect to server.\n\n"
                            + "Make sure ChatServer is running.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);

            throw new RuntimeException(
                    "Server not available");

        }

    }

    public void sendMessage(String msg) {

        try {

            if (out != null) {

                out.println(msg);

            }

        }
        catch (Exception e) {

            JOptionPane.showMessageDialog(null, "cannot send message");

        }

    }

    public void disconnect() {

        try {

            if (out != null) {

                out.println("/logout");

            }

            if (in != null) {

                in.close();

            }

            if (out != null) {

                out.close();

            }

            if (socket != null &&
                    !socket.isClosed()) {

                socket.close();

            }

            System.out.println(
                    "Disconnected from server");

        }
        catch (Exception e) {

            JOptionPane.showMessageDialog(null,"Cannot disconnect from server");

        }

    }

    public boolean isConnected() {

        return socket != null
                && socket.isConnected()
                && !socket.isClosed();

    }

    public String getUsername() {

        return username;

    }

}