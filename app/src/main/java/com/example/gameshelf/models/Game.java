package com.example.gameshelf.models;

import com.example.gameshelf.R;
import java.io.Serializable;

/**
 * Модель игры.
 * Хранит все основные данные: название, жанр, количество игроков,
 * длительность, описание, правила и ресурс изображения.
 */
public class Game implements Serializable {

    private int id;              // уникальный ID игры в БД
    private String title;        // название игры
    private String genre;        // жанр игры
    private int playersMin;      // минимальное число игроков
    private int playersMax;      // максимальное число игроков
    private int duration;        // длительность игры в минутах
    private String description;  // описание игры
    private String rules;        // правила игры
    private int imageResId;      // ID изображения (R.drawable.*)

    /**
     * Конструктор для создания объекта игры.
     * @param id уникальный ID
     * @param title название
     * @param genre жанр
     * @param playersMin мин. игроков
     * @param playersMax макс. игроков
     * @param duration длительность
     * @param description описание
     * @param rules правила
     * @param imageResId ресурс изображения
     */
    public Game(int id, String title, String genre, int playersMin, int playersMax,
                int duration, String description, String rules, int imageResId) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.playersMin = playersMin;
        this.playersMax = playersMax;
        this.duration = duration;
        this.description = description;
        this.rules = rules;
        this.imageResId = imageResId; // сразу R.drawable.*
    }

    // --- Геттеры ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getPlayersMin() { return playersMin; }
    public int getPlayersMax() { return playersMax; }
    public int getDuration() { return duration; }
    public String getDescription() { return description; }
    public String getRules() { return rules; }
    public int getImageResId() { return imageResId; }

    // --- Сеттеры ---
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setPlayersMin(int playersMin) { this.playersMin = playersMin; }
    public void setPlayersMax(int playersMax) { this.playersMax = playersMax; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setDescription(String description) { this.description = description; }
    public void setRules(String rules) { this.rules = rules; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
}
