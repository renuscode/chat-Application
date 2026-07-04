package server;

import java.net.ServerSocket;
import java.net.Socket;

import javax.swing.JOptionPane;

public class ChatServer {

    private static ServerSocket serverSocket;
    private static boolean running = false;

    public static void startServer() {

        try {

            System.out.println("Trying to start server...");

            serverSocket = new ServerSocket(5000);

            running = true;

            System.out.println("Server Started Successfully");

            while(running) {

                Socket socket = serverSocket.accept();

                ClientHandler handler =
                        new ClientHandler(socket);

                new Thread(handler).start();
            }

        }
        catch(java.net.SocketException e) {

            if(running) {

                System.out.println("Server Error:");
                //e.printStackTrace();

            }

        }
        catch(Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot start server");

        }
        
    }
    public static void stopServer() {

        try {

            running = false;

            if(serverSocket != null &&
                    !serverSocket.isClosed()) {

                serverSocket.close();

                System.out.println("Server Stopped");
            }

        }
        catch(Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot stop server");
        }
    }

    public static boolean isRunning() {

        return running;
    }

	
}