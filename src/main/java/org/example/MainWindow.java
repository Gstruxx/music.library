
package org.example;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    private final MusicClient client = new MusicClient();

    private final JTextArea display = new JTextArea();
    private final JLabel sectionTitle = new JLabel("Исполнители");

    private String currentSection = "Исполнители";

    private final Color BACKGROUND = new Color(24, 24, 30);
    private final Color PANEL = new Color(34, 34, 43);
    private final Color ACCENT = new Color(145, 90, 255);
    private final Color TEXT = new Color(235, 235, 245);

    public MainWindow() {
        setTitle("Music Library");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        createInterface();
        refresh();
        setVisible(true);
    }

    private void createInterface() {

        // БОКОВАЯ ПАНЕЛЬ

        JPanel sidebar = new JPanel();
        sidebar.setBackground(PANEL);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new GridLayout(8, 1, 5, 5));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel logo = new JLabel("  MUSIC LIBRARY");
        logo.setForeground(ACCENT);
        logo.setFont(new Font("Arial", Font.BOLD, 19));
        sidebar.add(logo);

        addSectionButton(sidebar, "Исполнители");
        addSectionButton(sidebar, "Альбомы");
        addSectionButton(sidebar, "Треки");
        addSectionButton(sidebar, "Жанры");
        addSectionButton(sidebar, "Плейлисты");

        JButton refreshButton = createButton("Обновить список");
        refreshButton.addActionListener(e -> refresh());
        sidebar.add(refreshButton);

        add(sidebar, BorderLayout.WEST);

        // ЦЕНТРАЛЬНАЯ ЧАСТЬ

        JPanel center = new JPanel(new BorderLayout(10, 15));
        center.setBackground(BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        sectionTitle.setForeground(TEXT);
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 25));

        center.add(sectionTitle, BorderLayout.NORTH);

        display.setEditable(false);
        display.setBackground(PANEL);
        display.setForeground(TEXT);
        display.setCaretColor(TEXT);
        display.setFont(new Font("Monospaced", Font.PLAIN, 15));
        display.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(display);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        center.add(scrollPane, BorderLayout.CENTER);

        // КНОПКИ УПРАВЛЕНИЯ

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.setBackground(BACKGROUND);

        JButton addButton = createButton("Добавить");
        JButton editButton = createButton("Изменить");
        JButton deleteButton = createButton("Удалить");
        JButton contentsButton = createButton("Содержимое");
        JButton addTrackButton = createButton("Добавить трек");
        JButton removeTrackButton = createButton("Убрать трек");

        addButton.addActionListener(e -> addRecord());
        editButton.addActionListener(e -> editRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        contentsButton.addActionListener(e -> showPlaylistTracks());
        addTrackButton.addActionListener(e -> addTrackToPlaylist());
        removeTrackButton.addActionListener(e -> removeTrackFromPlaylist());

        controls.add(addButton);
        controls.add(editButton);
        controls.add(deleteButton);
        controls.add(contentsButton);
        controls.add(addTrackButton);
        controls.add(removeTrackButton);

        center.add(controls, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
    }

    private void addSectionButton(JPanel panel, String name) {
        JButton button = createButton(name);

        button.addActionListener(e -> {
            currentSection = name;
            sectionTitle.setText(name);
            refresh();
        });

        panel.add(button);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PANEL);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==============================
    // ОБНОВЛЕНИЕ СПИСКА
    // ==============================

    private void refresh() {
        String result;

        switch (currentSection) {
            case "Исполнители":
                result = client.getArtists();
                break;

            case "Альбомы":
                result = client.getAlbums();
                break;

            case "Треки":
                result = client.getTracks();
                break;

            case "Жанры":
                result = client.getGenres();
                break;

            case "Плейлисты":
                result = client.getPlaylists();
                break;

            default:
                result = "Неизвестный раздел";
        }

        display.setText(result);
        display.setCaretPosition(0);
    }

    // ==============================
    // ДОБАВЛЕНИЕ
    // ==============================

    private void addRecord() {
        try {
            switch (currentSection) {

                case "Исполнители": {
                    String name = ask("Название исполнителя:");
                    if (name == null) return;

                    showResult(client.addArtist(name));
                    break;
                }

                case "Жанры": {
                    String name = ask("Название жанра:");
                    if (name == null) return;

                    showResult(client.addGenre(name));
                    break;
                }

                case "Альбомы": {
                    String title = ask("Название альбома:");
                    if (title == null) return;

                    int year = askInt("Год выпуска:");
                    int artistId = askInt("ID исполнителя:");

                    showResult(client.addAlbum(title, year, artistId));
                    break;
                }

                case "Треки": {
                    String title = ask("Название трека:");
                    if (title == null) return;

                    int duration = askInt("Длительность в секундах:");
                    int albumId = askInt("ID альбома:");
                    int genreId = askInt("ID жанра:");

                    showResult(client.addTrack(
                            title, duration, albumId, genreId
                    ));
                    break;
                }

                case "Плейлисты": {
                    String name = ask("Название плейлиста:");
                    if (name == null) return;

                    showResult(client.addPlaylist(name));
                    break;
                }
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    // ==============================
    // РЕДАКТИРОВАНИЕ
    // ==============================

    private void editRecord() {
        try {
            int id = askInt("ID записи, которую нужно изменить:");

            switch (currentSection) {

                case "Исполнители": {
                    String name = ask("Новое название исполнителя:");
                    if (name == null) return;

                    showResult(client.updateArtist(id, name));
                    break;
                }

                case "Жанры": {
                    String name = ask("Новое название жанра:");
                    if (name == null) return;

                    showResult(client.updateGenre(id, name));
                    break;
                }

                case "Альбомы": {
                    String title = ask("Новое название альбома:");
                    if (title == null) return;

                    int year = askInt("Новый год выпуска:");
                    int artistId = askInt("Новый ID исполнителя:");

                    showResult(client.updateAlbum(
                            id, title, year, artistId
                    ));
                    break;
                }

                case "Треки": {
                    String title = ask("Новое название трека:");
                    if (title == null) return;

                    int duration = askInt("Новая длительность в секундах:");
                    int albumId = askInt("Новый ID альбома:");
                    int genreId = askInt("Новый ID жанра:");

                    showResult(client.updateTrack(
                            id, title, duration, albumId, genreId
                    ));
                    break;
                }

                case "Плейлисты": {
                    String name = ask("Новое название плейлиста:");
                    if (name == null) return;

                    showResult(client.updatePlaylist(id, name));
                    break;
                }
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    // ==============================
    // УДАЛЕНИЕ
    // ==============================

    private void deleteRecord() {
        try {
            int id = askInt("ID записи, которую нужно удалить:");

            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Точно удалить запись с ID " + id + "?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION
            );

            if (answer != JOptionPane.YES_OPTION) return;

            String result;

            switch (currentSection) {
                case "Исполнители":
                    result = client.deleteArtist(id);
                    break;

                case "Альбомы":
                    result = client.deleteAlbum(id);
                    break;

                case "Треки":
                    result = client.deleteTrack(id);
                    break;

                case "Жанры":
                    result = client.deleteGenre(id);
                    break;

                case "Плейлисты":
                    result = client.deletePlaylist(id);
                    break;

                default:
                    result = "Неизвестный раздел";
            }

            showResult(result);

        } catch (Exception e) {
            showError(e);
        }
    }

    // ==============================
    // РАБОТА С ТРЕКАМИ В ПЛЕЙЛИСТЕ
    // ==============================

    private void showPlaylistTracks() {
        if (!isPlaylistSection()) return;

        try {
            int playlistId = askInt("ID плейлиста:");

            String result = client.getPlaylistTracks(playlistId);

            display.setText(result);
            display.setCaretPosition(0);

        } catch (Exception e) {
            showError(e);
        }
    }

    private void addTrackToPlaylist() {
        if (!isPlaylistSection()) return;

        try {
            int playlistId = askInt("ID плейлиста:");
            int trackId = askInt("ID трека:");

            showResult(
                    client.addTrackToPlaylist(playlistId, trackId)
            );

        } catch (Exception e) {
            showError(e);
        }
    }

    private void removeTrackFromPlaylist() {
        if (!isPlaylistSection()) return;

        try {
            int playlistId = askInt("ID плейлиста:");
            int trackId = askInt("ID трека:");

            showResult(
                    client.removeTrackFromPlaylist(playlistId, trackId)
            );

        } catch (Exception e) {
            showError(e);
        }
    }

    private boolean isPlaylistSection() {
        if (!currentSection.equals("Плейлисты")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Сначала открой раздел «Плейлисты»."
            );
            return false;
        }

        return true;
    }

    // ==============================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ==============================

    private String ask(String message) {
        String value = JOptionPane.showInputDialog(this, message);

        if (value == null) return null;

        value = value.trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException("Поле не должно быть пустым.");
        }

        return value;
    }

    private int askInt(String message) {
        String value = ask(message);

        if (value == null) {
            throw new IllegalArgumentException("Операция отменена.");
        }

        return Integer.parseInt(value);
    }

    private void showResult(String result) {
        JOptionPane.showMessageDialog(
                this,
                result,
                "Music Library",
                JOptionPane.INFORMATION_MESSAGE
        );

        refresh();
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Ошибка: " + e.getMessage(),
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
