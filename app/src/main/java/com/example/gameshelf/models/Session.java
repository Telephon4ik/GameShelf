package com.example.gameshelf.models;

/**
 * Модель игровой сессии.
 * Хранит информацию о сыгранной партии:
 * название игры, дату, игроков, победителя, комментарий и длительность.
 */
public class Session {

    private int id;           // уникальный ID сессии
    private String gameTitle; // название игры
    private String date;      // дата сессии
    private String players;   // список игроков
    private String winner;    // победитель
    private String comment;   // комментарий к сессии
    private int duration;     // длительность игры в минутах

    /**
     * Конструктор для создания сессии.
     */
    public Session(int id, String gameTitle, String date, String players,
                   String winner, String comment, int duration) {
        this.id = id;
        this.gameTitle = gameTitle;
        this.date = date;
        this.players = players;
        this.winner = winner;
        this.comment = comment;
        this.duration = duration;
    }

    // --- Геттеры ---
    public int getId() { return id; }
    public String getGameTitle() { return gameTitle; }
    public String getDate() { return date; }
    public String getPlayers() { return players; }
    public String getWinner() { return winner; }
    public String getComment() { return comment; }
    public int getDuration() { return duration; }

    // --- Сеттеры для редактирования полей ---
    public void setPlayers(String players) { this.players = players; }
    public void setWinner(String winner) { this.winner = winner; }
    public void setComment(String comment) { this.comment = comment; }
    public void setDuration(int duration) { this.duration = duration; }
}
