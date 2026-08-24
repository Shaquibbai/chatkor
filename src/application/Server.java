package application;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static final int PORT = 5001;

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket = new ServerSocket(PORT);

            System.out.println("Server Started...");

            while(true) {

                Socket socket = serverSocket.accept();

                System.out.println("Client Connected.");

                ClientHandler client =
                        new ClientHandler(socket);

                client.start();

            }

        }

        catch(IOException e) {

            e.printStackTrace();

        }

    }

}