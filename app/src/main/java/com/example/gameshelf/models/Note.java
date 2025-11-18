package com.example.gameshelf.models;

import java.io.Serializable;

/**
 * Модель заметки.
 * Хранит уникальный ID и текст заметки.
 */
public class Note implements Serializable {

    private int id;      // уникальный ID заметки в БД
    private String text; // текст заметки

    /**
     * Конструктор для создания заметки.
     * @param id уникальный ID
     * @param text текст заметки
     */
    public Note(int id, String text) {
        this.id = id;
        this.text = text;
    }

    // --- Геттеры ---
    public int getId() { return id; }
    public String getText() { return text; }

    // --- Сеттеры ---
    public void setText(String text) { this.text = text; }
}
