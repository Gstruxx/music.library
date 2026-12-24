package org.example;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class MusicClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private String sendCommand(String command) {
        try (
                Socket socket = new Socket(HOST, PORT);
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()))
        ) {
            out.println(command);

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = in.readLine()) != null) {
                response.append(line).append("\n");
            }

            return response.toString().trim();

        } catch (IOException e) {
            return "Ошибка подключения к серверу: " + e.getMessage();
        }
    }

    // ИСПОЛНИТЕЛИ

    public String getArtists() {
        return sendCommand("SHOW_ARTISTS");
    }

    public String addArtist(String name) {
        return sendCommand("ADD_ARTIST:" + name);
    }

    public String updateArtist(int id, String name) {
        return sendCommand("UPDATE_ARTIST:" + id + ":" + name);
    }

    public String deleteArtist(int id) {
        return sendCommand("DELETE_ARTIST:" + id);
    }

    // ЖАНРЫ

    public String getGenres() {
        return sendCommand("SHOW_GENRES");
    }

    public String addGenre(String name) {
        return sendCommand("ADD_GENRE:" + name);
    }

    public String updateGenre(int id, String name) {
        return sendCommand("UPDATE_GENRE:" + id + ":" + name);
    }

    public String deleteGenre(int id) {
        return sendCommand("DELETE_GENRE:" + id);
    }

    // АЛЬБОМЫ

    public String getAlbums() {
        return sendCommand("SHOW_ALBUMS");
    }

    public String addAlbum(String title, int year, int artistId) {
        return sendCommand(
                "ADD_ALBUM:" + title + ":" + year + ":" + artistId);
    }

    public String updateAlbum(
            int id, String title, int year, int artistId) {
        return sendCommand(
                "UPDATE_ALBUM:" + id + ":" + title + ":" + year + ":" + artistId);
    }

    public String deleteAlbum(int id) {
        return sendCommand("DELETE_ALBUM:" + id);
    }

    // ТРЕКИ

    public String getTracks() {
        return sendCommand("SHOW_TRACKS");
    }

    public String addTrack(
            String title, int duration, int albumId, int genreId) {
        return sendCommand(
                "ADD_TRACK:" + title + ":" + duration + ":" + albumId + ":" + genreId);
    }

    public String updateTrack(
            int id, String title, int duration, int albumId, int genreId) {
        return sendCommand(
                "UPDATE_TRACK:" + id + ":" + title + ":" +
                        duration + ":" + albumId + ":" + genreId);
    }

    public String deleteTrack(int id) {
        return sendCommand("DELETE_TRACK:" + id);
    }

    // ПЛЕЙЛИСТЫ

    public String getPlaylists() {
        return sendCommand("SHOW_PLAYLISTS");
    }

    public String addPlaylist(String name) {
        return sendCommand("ADD_PLAYLIST:" + name);
    }

    public String updatePlaylist(int id, String name) {
        return sendCommand("UPDATE_PLAYLIST:" + id + ":" + name);
    }

    public String deletePlaylist(int id) {
        return sendCommand("DELETE_PLAYLIST:" + id);
    }

    public String getPlaylistTracks(int playlistId) {
        return sendCommand("SHOW_PLAYLIST_TRACKS:" + playlistId);
    }

    public String addTrackToPlaylist(int playlistId, int trackId) {
        return sendCommand(
                "ADD_TRACK_TO_PLAYLIST:" + playlistId + ":" + trackId);
    }

    public String removeTrackFromPlaylist(int playlistId, int trackId) {
        return sendCommand(
                "REMOVE_TRACK_FROM_PLAYLIST:" + playlistId + ":" + trackId);
    }
}
