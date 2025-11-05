package com.example.gameshelf.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gameshelf.models.Game;
import com.example.gameshelf.models.Session;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "gameshelf.db";
    private static final int DATABASE_VERSION = 9;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE games (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "genre TEXT," +
                "players_min INTEGER," +
                "players_max INTEGER," +
                "duration INTEGER," +
                "description TEXT," +
                "rules TEXT," +
                "image_name TEXT" +
                ")");

        db.execSQL("CREATE TABLE collection (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER, " +
                "date_added TEXT, " +
                "FOREIGN KEY(game_id) REFERENCES games(id)" +
                ")");

        db.execSQL("CREATE TABLE notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER, " +
                "text TEXT, " +
                "date TEXT, " +
                "FOREIGN KEY(game_id) REFERENCES games(id)" +
                ")");

        db.execSQL("CREATE TABLE sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER, " +
                "date TEXT, " +
                "players TEXT, " +
                "winner TEXT, " +
                "comment TEXT, " +
                "duration INTEGER, " +
                "FOREIGN KEY(game_id) REFERENCES games(id)" +
                ")");


        // тестовые игры
        db.execSQL("INSERT INTO games (title, genre, players_min, players_max, duration, description, rules, image_name) VALUES " +
                "('Имаджинариум', 'Ассоциации', 4, 7, 40, " +
                "'Игроки придумывают ассоциации к сюрреалистичным картинкам и угадывают друг друга.', " +
                "'Каждому раздаются карты. В свой ход игрок загадывает ассоциацию, остальные выбирают подходящие карты. Все голосуют за вариант, который считают правильным.', " +
                "'imaginarium')," +
                "('Эволюция', 'Стратегия', 2, 6, 60, " +
                "'Создавайте новые виды и помогайте им выжить, адаптируясь к среде и хищникам.', " +
                "'Игроки развивают виды животных, добавляя им свойства. Важно выжить и получить больше пищи.', " +
                "'evolution')," +
                "('Свинтус', 'Карточная', 2, 10, 25, " +
                "'Весёлая карточная игра с юмором и спецкартами.', " +
                "'Сбрасывайте карты по цвету или символу, используйте специальные карты, чтобы мешать соперникам.', " +
                "'svintus')," +
                "('Манчкин', 'Приключения', 3, 6, 90, " +
                "'Руби монстров, хватай сокровища и подставляй друзей.', " +
                "'Игроки поднимают уровень, сражаясь с монстрами. Побеждает тот, кто первым достигнет десятого уровня.', " +
                "'munchkin')," +
                "('Alias. Скажи иначе', 'Пати-игра', 4, 12, 30, " +
                "'Объясняй слова, не называя их напрямую.', " +
                "'Один игрок объясняет слова, другие угадывают. Чем больше угадано — тем больше очков.', " +
                "'alias')," +
                "('Берсерк: Герои', 'Карточная', 2, 2, 45, " +
                "'Тактические дуэли героев и существ с уникальными колодами.', " +
                "'Игроки собирают колоды героев и сражаются, используя карты существ и заклинаний.', " +
                "'berserk')," +
                "('Запретный остров', 'Кооперативная', 2, 4, 45, " +
                "'Командная игра: спасайтесь с острова, который постепенно тонет.', " +
                "'Игроки вместе исследуют остров, собирают артефакты и стараются успеть улететь до того, как остров уйдёт под воду.', " +
                "'forbidden_island')," +
                "('7 чудес', 'Стратегия', 3, 7, 35, " +
                "'Постройте своё древнее чудо света.', " +
                "'Игра идёт в три эпохи. Игроки выбирают карты, развивают цивилизацию и строят чудо.', " +
                "'seven_wonders')," +
                "('Диксит', 'Ассоциации', 3, 6, 30, " +
                "'Мягкая атмосферная игра с воображением.', " +
                "'Игрок придумывает фразу к своей карте, остальные подбирают похожие. Все голосуют.', " +
                "'dixit')," +
                "('Колонизаторы', 'Экономика', 3, 4, 90, " +
                "'Стройте поселения, торгуйте и боритесь за остров.', " +
                "'Игроки добывают ресурсы, строят дороги и поселения. Побеждает тот, кто первым набирает 10 очков.', " +
                "'catan')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        db.execSQL("DROP TABLE IF EXISTS collection");
        db.execSQL("DROP TABLE IF EXISTS games");
        db.execSQL("DROP TABLE IF EXISTS sessions");
        onCreate(db);
    }

    // ---------- Методы для коллекции ----------
    public boolean isInCollection(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM collection WHERE game_id = ?", new String[]{String.valueOf(gameId)});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean addToCollection(Game game) {
        if (isInCollection(game.getId())) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", game.getId());
        long result = db.insert("collection", null, values);
        return result != -1;
    }
    public List<Game> getCollectionGames() {
        List<Game> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT g.id, g.title, g.genre, g.players_min, g.players_max, g.duration, g.description, g.rules, g.image_name " +
                        "FROM games g " +
                        "INNER JOIN collection c ON g.id = c.game_id " +
                        "ORDER BY c.date_added DESC", null
        );
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new Game(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getInt(3),
                        cursor.getInt(4),
                        cursor.getInt(5),
                        cursor.getString(6),
                        cursor.getString(7),
                        cursor.getString(8)
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public boolean removeFromCollection(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("collection", "game_id=?", new String[]{String.valueOf(gameId)});
        return rows > 0;
    }
    // ---------- Методы для заметок ----------
    public boolean addNote(int gameId, String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", gameId);
        values.put("text", text); // <-- вот здесь было note_text, исправлено
        long result = db.insert("notes", null, values);
        return result != -1;
    }

    public Cursor getAllNotes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, text, date FROM notes ORDER BY id DESC", null);
    }

    public Cursor getNotesByGame(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, text, date FROM notes WHERE game_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(gameId)}
        );
    }
    public boolean updateNote(int noteId, String newText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("text", newText);
        int rows = db.update("notes", values, "id=?", new String[]{String.valueOf(noteId)});
        return rows > 0;
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("notes", "id=?", new String[]{String.valueOf(noteId)});
        return rows > 0;
    }
    public boolean addSession(int gameId, String date, String players, String winner, String comment, int duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", gameId);
        values.put("date", date);
        values.put("players", players);
        values.put("winner", winner);
        values.put("comment", comment);
        values.put("duration", duration);
        long result = db.insert("sessions", null, values);
        return result != -1;
    }
    // обновление сессии
    public boolean updateSession(int sessionId, String players, String winner, String comment, int duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("players", players);
        values.put("winner", winner);
        values.put("comment", comment);
        values.put("duration", duration);
        int rows = db.update("sessions", values, "id=?", new String[]{String.valueOf(sessionId)});
        return rows > 0;
    }

    public boolean deleteSession(int sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("sessions", "id=?", new String[]{String.valueOf(sessionId)});
        return rows > 0;
    }
    public Session getSessionById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.id, g.title AS gameTitle, s.date, s.players, s.winner, s.comment, s.duration " +
                        "FROM sessions s " +
                        "JOIN games g ON s.game_id = g.id " +
                        "WHERE s.id = ?",
                new String[]{String.valueOf(id)}
        );

        Session session = null;
        if (cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex("id");
            int titleIndex = cursor.getColumnIndex("gameTitle");
            int dateIndex = cursor.getColumnIndex("date");
            int playersIndex = cursor.getColumnIndex("players");
            int winnerIndex = cursor.getColumnIndex("winner");
            int commentIndex = cursor.getColumnIndex("comment");
            int durationIndex = cursor.getColumnIndex("duration");

            session = new Session(
                    cursor.getInt(idIndex),
                    cursor.getString(titleIndex),
                    cursor.getString(dateIndex),
                    cursor.getString(playersIndex),
                    cursor.getString(winnerIndex),
                    cursor.getString(commentIndex),
                    cursor.getInt(durationIndex)
            );
        }

        cursor.close();
        db.close();
        return session;
    }


    public Cursor getAllSessions() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT s.id AS id, " +
                        "g.title AS gameTitle, " +
                        "s.date AS date, " +
                        "s.players AS players, " +
                        "s.winner AS winner, " +
                        "s.comment AS comment, " +
                        "s.duration AS duration " +  
                        "FROM sessions s " +
                        "JOIN games g ON s.game_id = g.id " +
                        "ORDER BY s.date DESC",
                null
        );
    }

}