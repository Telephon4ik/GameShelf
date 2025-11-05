package com.example.gameshelf.models;

import android.content.Context;
import com.example.gameshelf.R;

import java.io.Serializable;

public class Game implements Serializable {
    private int id;
    private String title;
    private String genre;
    private int playersMin;
    private int playersMax;
    private int duration;
    private String description;
    private String rules;       // новые правила
    private String imageName;   // имя файла из drawable без расширения

    public Game(int id, String title, String genre, int playersMin, int playersMax,
                int duration, String description, String rules, String imageName) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.playersMin = playersMin;
        this.playersMax = playersMax;
        this.duration = duration;
        this.description = description;
        this.rules = rules;
        this.imageName = imageName;
    }

    // --- Геттеры и сеттеры ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getPlayersMin() { return playersMin; }
    public int getPlayersMax() { return playersMax; }
    public int getDuration() { return duration; }
    public String getDescription() { return description; }
    public String getRules() { return rules; }
    public String getImageName() { return imageName; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setPlayersMin(int playersMin) { this.playersMin = playersMin; }
    public void setPlayersMax(int playersMax) { this.playersMax = playersMax; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setDescription(String description) { this.description = description; }
    public void setRules(String rules) { this.rules = rules; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    // --- Метод для получения ID изображения ---
    public int getImageResId(Context context) {
        int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        return resId != 0 ? resId : R.drawable.ic_game_placeholder;
    }
}
