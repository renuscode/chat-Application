package server;

import java.io.*;
import java.net.Socket;

import javax.swing.JOptionPane;

import chatapppack.ChatLogger;
import chatapppack.OnlineUserManager;
import dao.GroupDAO;
import dao.MessageDAO;
import dao.UserDAO;
import model.Message;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String username;

    public ClientHandler(Socket socket) {

        this.socket = socket;

        try {

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(),
                    true);

        }
        catch (Exception e) {

            e.printStackTrace();

        }

    }

    @Override
    public void run() {

        try {

            username = in.readLine();

            if (username == null ||
                    username.isBlank()) {

                return;

            }

            OnlineUserManager.addUser(
                    username,
                    out);

            System.out.println(
                    username + " connected.");

            broadcast(
                    "PUBLIC|SERVER|*** "
                            + username
                            + " joined the chat ***");

            updateOnlineUsers();

            String msg;

            while ((msg = in.readLine()) != null) {

                if (msg.equalsIgnoreCase("/logout")) {

                    break;

                }

                else if (msg.startsWith("@")) {

                    sendPrivate(msg);

                }

                else if (msg.startsWith("#")) {

                    sendGroup(msg);

                }

                else {

                    broadcast(
                            "PUBLIC|"
                                    + username
                                    + "|"
                                    + msg);

                    savePublicMessage(msg);

                }

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get users");

        }
        finally {

            disconnect();

        }

    }

    private void savePublicMessage(String msg) {

        try {

            UserDAO userDAO =
                    new UserDAO();

            int senderId =
                    userDAO.getUserIdByUsername(
                            username);

            MessageDAO dao =
                    new MessageDAO();

            dao.saveMessage(

                    new Message(
                            senderId,
                            null,
                            null,
                            msg,
                            "PUBLIC")

            );

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot save messages");

        }

    }
    private void sendPrivate(String msg) {

        try {

            int space = msg.indexOf(" ");

            if (space == -1) {

                out.println("PUBLIC|SERVER|Invalid private message");

                return;

            }

            String receiver =
                    msg.substring(1, space);

            String privateMsg =
                    msg.substring(space + 1);

            PrintWriter receiverOut =
                    OnlineUserManager
                            .getUsers()
                            .get(receiver);

            if (receiverOut != null) {

                receiverOut.println(
                        "PRIVATE|"
                                + username
                                + "|"
                                + receiver
                                + "|"
                                + privateMsg);

                out.println(
                        "PRIVATE|"
                                + username
                                + "|"
                                + receiver
                                + "|"
                                + privateMsg);

                UserDAO userDAO =
                        new UserDAO();

                int senderId =
                        userDAO.getUserIdByUsername(
                                username);

                int receiverId =
                        userDAO.getUserIdByUsername(
                                receiver);

                MessageDAO dao =
                        new MessageDAO();

                dao.saveMessage(
                        new Message(
                                senderId,
                                receiverId,
                                null,
                                privateMsg,
                                "PRIVATE"));

            }
            else {

                out.println(
                        "PUBLIC|SERVER|"
                                + receiver
                                + " is offline");

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get messages privately");

        }

    }


    private void sendGroup(String msg) {

        try {

            int space = msg.indexOf(" ");

            if (space == -1) {

                return;

            }

            String groupName =
                    msg.substring(1, space);

            String groupMsg =
                    msg.substring(space + 1);

            GroupDAO groupDAO =
                    new GroupDAO();

            int groupId =
                    groupDAO.getGroupId(groupName);

            if (groupId == -1) {

                out.println(
                        "PUBLIC|SERVER|Group not found");

                return;

            }

            for (String member :
                    groupDAO.getGroupMembers(groupId)) {

                PrintWriter memberOut =
                        OnlineUserManager
                                .getUsers()
                                .get(member);

                if (memberOut != null) {

                    memberOut.println(
                            "GROUP|"
                                    + groupName
                                    + "|"
                                    + username
                                    + "|"
                                    + groupMsg);

                }

            }

            UserDAO userDAO =
                    new UserDAO();

            int senderId =
                    userDAO.getUserIdByUsername(
                            username);

            MessageDAO dao =
                    new MessageDAO();

            dao.saveMessage(
                    new Message(
                            senderId,
                            null,
                            groupId,
                            groupMsg,
                            "GROUP"));

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot send messages to the group");

        }

    }


    private void broadcast(String msg) {

        for (PrintWriter writer :
                OnlineUserManager
                        .getUsers()
                        .values()) {

            writer.println(msg);

        }

    }


    private void updateOnlineUsers() {

        StringBuilder sb =
                new StringBuilder();

        sb.append("ONLINE|");

        for (String user :
                OnlineUserManager
                        .getUsers()
                        .keySet()) {

            sb.append(user)
                    .append(",");

        }

        String users =
                sb.toString();

        for (PrintWriter writer :
                OnlineUserManager
                        .getUsers()
                        .values()) {

            writer.println(users);

        }

    }


    private void disconnect() {

        try {

            if (username != null) {

                OnlineUserManager.removeUser(
                        username);

                broadcast(
                        "PUBLIC|SERVER|*** "
                                + username
                                + " left the chat ***");

                updateOnlineUsers();

                UserDAO userDAO =
                        new UserDAO();

                int userId =
                        userDAO.getUserIdByUsername(
                                username);

                ChatLogger.logActivity(
                        userId,
                        "Logged Out");

                userDAO.updateStatus(
                        username,
                        "OFFLINE");

            }

            if (in != null)
                in.close();

            if (out != null)
                out.close();

            if (socket != null &&
                    !socket.isClosed())
                socket.close();

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot disconnect");

        }

    }
}