package com.example.gameshelf.models;

public class Session {
    private int id;
    private String gameTitle;
    private String date;
    private String players;
    private String winner;
    private String comment;
    private int duration;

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

    public int getId() { return id; }
    public String getGameTitle() { return gameTitle; }
    public String getDate() { return date; }
    public String getPlayers() { return players; }
    public String getWinner() { return winner; }
    public String getComment() { return comment; }
    public int getDuration() { return duration; }

    // Добавляем сеттеры
    public void setPlayers(String players) { this.players = players; }
    public void setWinner(String winner) { this.winner = winner; }
    public void setComment(String comment) { this.comment = comment; }
    public void setDuration(int duration) { this.duration = duration; }
}

