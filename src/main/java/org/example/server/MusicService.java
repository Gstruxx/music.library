
package org.example.server;

import org.example.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MusicService {

    // ==============================
    // ИСПОЛНИТЕЛИ
    // ==============================

    public String getArtists() {
        return getList(
                "SELECT id, name FROM artists ORDER BY id",
                "Исполнители"
        );
    }

    public String addArtist(String name) {
        return add("INSERT INTO artists (name) VALUES (?)", name);
    }

    public String updateArtist(int id, String name) {
        return update(
                "UPDATE artists SET name = ? WHERE id = ?",
                name, id
        );
    }

    public String deleteArtist(int id) {
        return delete("DELETE FROM artists WHERE id = ?", id);
    }

    // ==============================
    // ЖАНРЫ
    // ==============================

    public String getGenres() {
        return getList(
                "SELECT id, name FROM genres ORDER BY id",
                "Жанры"
        );
    }

    public String addGenre(String name) {
        return add("INSERT INTO genres (name) VALUES (?)", name);
    }

    public String updateGenre(int id, String name) {
        return update(
                "UPDATE genres SET name = ? WHERE id = ?",
                name, id
        );
    }

    public String deleteGenre(int id) {
        return delete("DELETE FROM genres WHERE id = ?", id);
    }

    // ==============================
    // АЛЬБОМЫ
    // ==============================

    public String getAlbums() {
        String sql = """
                SELECT albums.id, albums.title, albums.release_year,
                       artists.name
                FROM albums
                JOIN artists ON albums.artist_id = artists.id
                ORDER BY albums.id
                """;

        return getCustomList(sql, "Альбомы");
    }

    public String addAlbum(String title, int year, int artistId) {
        String sql = """
                INSERT INTO albums (title, release_year, artist_id)
                VALUES (?, ?, ?)
                """;

        return execute(sql, title, year, artistId);
    }

    public String updateAlbum(int id, String title, int year, int artistId) {
        String sql = """
                UPDATE albums
                SET title = ?, release_year = ?, artist_id = ?
                WHERE id = ?
                """;

        return execute(sql, title, year, artistId, id);
    }

    public String deleteAlbum(int id) {
        return delete("DELETE FROM albums WHERE id = ?", id);
    }

    // ==============================
    // ТРЕКИ
    // ==============================

    public String getTracks() {
        String sql = """
                SELECT tracks.id, tracks.title, tracks.duration_seconds,
                       albums.title, genres.name
                FROM tracks
                JOIN albums ON tracks.album_id = albums.id
                LEFT JOIN genres ON tracks.genre_id = genres.id
                ORDER BY tracks.id
                """;

        return getCustomList(sql, "Треки");
    }

    public String addTrack(
            String title, int duration, int albumId, int genreId
    ) {
        String sql = """
                INSERT INTO tracks
                (title, duration_seconds, album_id, genre_id)
                VALUES (?, ?, ?, ?)
                """;

        return execute(sql, title, duration, albumId, genreId);
    }

    public String updateTrack(
            int id, String title, int duration, int albumId, int genreId
    ) {
        String sql = """
                UPDATE tracks
                SET title = ?, duration_seconds = ?,
                    album_id = ?, genre_id = ?
                WHERE id = ?
                """;

        return execute(sql, title, duration, albumId, genreId, id);
    }

    public String deleteTrack(int id) {
        String sql = "DELETE FROM tracks WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM playlist_tracks WHERE track_id = ?"
                             )) {
                    statement.setInt(1, id);
                    statement.executeUpdate();
                }

                int affected;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {
                    statement.setInt(1, id);
                    affected = statement.executeUpdate();
                }

                connection.commit();

                return affected > 0
                        ? "Трек удалён"
                        : "Трек с таким ID не найден";

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            return "Ошибка удаления трека: " + e.getMessage();
        }
    }

    // ==============================
    // ПЛЕЙЛИСТЫ
    // ==============================

    public String getPlaylists() {
        return getList(
                "SELECT id, name FROM playlists ORDER BY id",
                "Плейлисты"
        );
    }

    public String addPlaylist(String name) {
        return add("INSERT INTO playlists (name) VALUES (?)", name);
    }

    public String updatePlaylist(int id, String name) {
        return update(
                "UPDATE playlists SET name = ? WHERE id = ?",
                name, id
        );
    }

    public String deletePlaylist(int id) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM playlist_tracks WHERE playlist_id = ?"
                             )) {
                    statement.setInt(1, id);
                    statement.executeUpdate();
                }

                int affected;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM playlists WHERE id = ?"
                             )) {
                    statement.setInt(1, id);
                    affected = statement.executeUpdate();
                }

                connection.commit();

                return affected > 0
                        ? "Плейлист удалён"
                        : "Плейлист с таким ID не найден";

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            return "Ошибка удаления плейлиста: " + e.getMessage();
        }
    }

    public String getPlaylistTracks(int playlistId) {
        String sql = """
                SELECT tracks.id, tracks.title, tracks.duration_seconds
                FROM playlist_tracks
                JOIN tracks ON playlist_tracks.track_id = tracks.id
                WHERE playlist_tracks.playlist_id = ?
                ORDER BY tracks.id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, playlistId);

            try (ResultSet result = statement.executeQuery()) {
                StringBuilder answer = new StringBuilder();

                answer.append("Треки плейлиста №")
                        .append(playlistId).append(":\n");

                boolean found = false;

                while (result.next()) {
                    found = true;

                    answer.append("ID: ")
                            .append(result.getInt("id"))
                            .append(" | ")
                            .append(result.getString("title"))
                            .append(" | ")
                            .append(result.getInt("duration_seconds"))
                            .append(" сек.\n");
                }

                if (!found) {
                    answer.append("В плейлисте пока нет треков.");
                }

                return answer.toString();
            }

        } catch (SQLException e) {
            return "Ошибка получения треков плейлиста: " + e.getMessage();
        }
    }

    public String addTrackToPlaylist(int playlistId, int trackId) {
        String sql = """
                INSERT INTO playlist_tracks (playlist_id, track_id)
                VALUES (?, ?)
                """;

        return execute(sql, playlistId, trackId);
    }

    public String removeTrackFromPlaylist(int playlistId, int trackId) {
        String sql = """
                DELETE FROM playlist_tracks
                WHERE playlist_id = ? AND track_id = ?
                """;

        return execute(sql, playlistId, trackId);
    }

    // ==============================
    // ОБЩИЕ МЕТОДЫ ДЛЯ БАЗЫ ДАННЫХ
    // ==============================

    private String getList(String sql, String title) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            StringBuilder answer = new StringBuilder(title).append(":\n");
            boolean found = false;

            while (result.next()) {
                found = true;

                answer.append(result.getInt("id"))
                        .append(". ")
                        .append(result.getString("name"))
                        .append("\n");
            }

            if (!found) {
                answer.append("Список пуст.");
            }

            return answer.toString();

        } catch (SQLException e) {
            return "Ошибка получения списка: " + e.getMessage();
        }
    }

    private String getCustomList(String sql, String title) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            StringBuilder answer = new StringBuilder(title).append(":\n");
            boolean found = false;

            while (result.next()) {
                found = true;

                for (int i = 1; i <= result.getMetaData().getColumnCount(); i++) {
                    if (i > 1) {
                        answer.append(" | ");
                    }

                    Object value = result.getObject(i);
                    answer.append(value == null ? "Не указан" : value);
                }

                answer.append("\n");
            }

            if (!found) {
                answer.append("Список пуст.");
            }

            return answer.toString();

        } catch (SQLException e) {
            return "Ошибка получения списка: " + e.getMessage();
        }
    }

    private String add(String sql, String name) {
        return execute(sql, name);
    }

    private String update(String sql, String name, int id) {
        return execute(sql, name, id);
    }

    private String delete(String sql, int id) {
        return execute(sql, id);
    }

    private String execute(String sql, Object... values) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            int affected = statement.executeUpdate();

            return affected > 0
                    ? "Операция выполнена успешно"
                    : "Запись не найдена";

        } catch (SQLException e) {
            return "Ошибка базы данных: " + e.getMessage();
        }
    }
}
