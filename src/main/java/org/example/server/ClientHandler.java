
package org.example.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final MusicService musicService;

    public ClientHandler(Socket clientSocket, MusicService musicService) {
        this.clientSocket = clientSocket;
        this.musicService = musicService;
    }

    @Override
    public void run() {
        try (
                Socket socket = clientSocket;
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                )
        ) {
            String command = in.readLine();

            if (command == null || command.isBlank()) {
                out.println("Ошибка: пустая команда");
                return;
            }

            String[] parts = command.split(":", 6);
            String response;

            try {
                switch (parts[0]) {

                    case "SHOW_ARTISTS":
                        response = musicService.getArtists();
                        break;
                    case "ADD_ARTIST":
                        response = musicService.addArtist(parts[1]);
                        break;
                    case "UPDATE_ARTIST":
                        response = musicService.updateArtist(
                                Integer.parseInt(parts[1]), parts[2]);
                        break;
                    case "DELETE_ARTIST":
                        response = musicService.deleteArtist(
                                Integer.parseInt(parts[1]));
                        break;

                    case "SHOW_GENRES":
                        response = musicService.getGenres();
                        break;
                    case "ADD_GENRE":
                        response = musicService.addGenre(parts[1]);
                        break;
                    case "UPDATE_GENRE":
                        response = musicService.updateGenre(
                                Integer.parseInt(parts[1]), parts[2]);
                        break;
                    case "DELETE_GENRE":
                        response = musicService.deleteGenre(
                                Integer.parseInt(parts[1]));
                        break;

                    case "SHOW_ALBUMS":
                        response = musicService.getAlbums();
                        break;
                    case "ADD_ALBUM":
                        response = musicService.addAlbum(
                                parts[1],
                                Integer.parseInt(parts[2]),
                                Integer.parseInt(parts[3]));
                        break;
                    case "UPDATE_ALBUM":
                        response = musicService.updateAlbum(
                                Integer.parseInt(parts[1]),
                                parts[2],
                                Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]));
                        break;
                    case "DELETE_ALBUM":
                        response = musicService.deleteAlbum(
                                Integer.parseInt(parts[1]));
                        break;

                    case "SHOW_TRACKS":
                        response = musicService.getTracks();
                        break;
                    case "ADD_TRACK":
                        response = musicService.addTrack(
                                parts[1],
                                Integer.parseInt(parts[2]),
                                Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]));
                        break;
                    case "UPDATE_TRACK":
                        response = musicService.updateTrack(
                                Integer.parseInt(parts[1]),
                                parts[2],
                                Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]),
                                Integer.parseInt(parts[5]));
                        break;
                    case "DELETE_TRACK":
                        response = musicService.deleteTrack(
                                Integer.parseInt(parts[1]));
                        break;

                    // ПЛЕЙЛИСТЫ
                    case "SHOW_PLAYLISTS":
                        response = musicService.getPlaylists();
                        break;
                    case "ADD_PLAYLIST":
                        response = musicService.addPlaylist(parts[1]);
                        break;
                    case "UPDATE_PLAYLIST":
                        response = musicService.updatePlaylist(
                                Integer.parseInt(parts[1]), parts[2]);
                        break;
                    case "DELETE_PLAYLIST":
                        response = musicService.deletePlaylist(
                                Integer.parseInt(parts[1]));
                        break;
                    case "SHOW_PLAYLIST_TRACKS":
                        response = musicService.getPlaylistTracks(
                                Integer.parseInt(parts[1]));
                        break;
                    case "ADD_TRACK_TO_PLAYLIST":
                        response = musicService.addTrackToPlaylist(
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]));
                        break;
                    case "REMOVE_TRACK_FROM_PLAYLIST":
                        response = musicService.removeTrackFromPlaylist(
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]));
                        break;

                    default:
                        response = "Неизвестная команда: " + parts[0];
                        break;
                }

            } catch (Exception e) {
                response = "Ошибка выполнения команды: " + e.getMessage();
                System.out.println(response);
            }

            out.println(response);

        } catch (IOException e) {
            System.out.println(
                    "Ошибка соединения с клиентом: " + e.getMessage()
            );
        }
    }
}

