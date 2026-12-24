
package org.example;

public class ClientTest {

    public static void main(String[] args) {

        MusicClient client = new MusicClient();

        System.out.println("=== СПИСОК ИСПОЛНИТЕЛЕЙ ===");
        System.out.println(client.getArtists());

        System.out.println("=== ДОБАВЛЕНИЕ ИСПОЛНИТЕЛЯ ===");
        System.out.println(client.addArtist("Тестовый исполнитель"));

        System.out.println("=== ОБНОВЛЁННЫЙ СПИСОК ===");
        System.out.println(client.getArtists());
    }
}
