
package org.example.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MusicServer {

    private static final int PORT = 5000;

    public static void main(String[] args) {

        MusicService musicService = new MusicService();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("================================");
            System.out.println("     MUSIC LIBRARY SERVER");
            System.out.println("================================");
            System.out.println("Сервер запущен на порту " + PORT);
            System.out.println("Ожидание подключений...");

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("Подключился новый клиент!");

                ClientHandler handler =
                        new ClientHandler(clientSocket, musicService);

                Thread thread = new Thread(handler);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Ошибка запуска сервера:");
            e.printStackTrace();
        }
    }
}
