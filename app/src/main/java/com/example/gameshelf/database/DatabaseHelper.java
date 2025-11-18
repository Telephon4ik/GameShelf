package com.example.gameshelf.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gameshelf.R;
import com.example.gameshelf.models.Game;
import com.example.gameshelf.models.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для работы с локальной SQLite-базой.
 * Создаёт таблицы, выполняет CRUD-операции для игр, коллекции,
 * заметок и игровых сессий. Используется как единая точка
 * доступа к данным приложения.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "gameshelf.db";
    private static final int DATABASE_VERSION = 10;

    /** Контекст, нужен для доступа к ресурсам и загрузки изображений. */
    private final Context context;

    /**
     * Основной конструктор.
     * @param context контекст приложения
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    /**
     * Создаёт базу данных впервые.
     * Здесь создаются таблицы и вставляются тестовые игры.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Таблица с играми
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

        // Коллекция пользователя
        db.execSQL("CREATE TABLE collection (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER, " +
                "date_added TEXT, " +
                "FOREIGN KEY(game_id) REFERENCES games(id)" +
                ")");

        // Заметки к играм
        db.execSQL("CREATE TABLE notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "game_id INTEGER, " +
                "text TEXT, " +
                "date TEXT, " +
                "FOREIGN KEY(game_id) REFERENCES games(id)" +
                ")");

        // Сыгранные сессии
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

        // Тестовые данные для каталога игр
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

    /**
     * Вызывается при обновлении версии БД.
     * Все таблицы пересоздаются с нуля.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        db.execSQL("DROP TABLE IF EXISTS collection");
        db.execSQL("DROP TABLE IF EXISTS games");
        db.execSQL("DROP TABLE IF EXISTS sessions");
        onCreate(db);
    }

    // --------------------- Методы коллекции ---------------------

    /**
     * Проверяет, есть ли игра в коллекции пользователя.
     */
    public boolean isInCollection(int gameId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM collection WHERE game_id = ?",
                new String[]{String.valueOf(gameId)}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    /**
     * Добавляет игру в коллекцию.
     * @return true, если успешно
     */
    public boolean addToCollection(Game game) {
        if (isInCollection(game.getId())) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", game.getId());
        values.put("date_added", System.currentTimeMillis());

        return db.insert("collection", null, values) != -1;
    }

    /**
     * Возвращает все игры, добавленные пользователем.
     */
    public List<Game> getCollectionGames() {
        List<Game> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT g.id, g.title, g.genre, g.players_min, g.players_max, g.duration, " +
                            "g.description, g.rules, g.image_name " +
                            "FROM games g " +
                            "JOIN collection c ON g.id = c.game_id " +
                            "ORDER BY c.date_added DESC",
                    null
            );

            if (cursor.moveToFirst()) {
                do list.add(mapCursorToGame(cursor));
                while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    /**
     * Удаляет игру из коллекции.
     */
    public boolean removeFromCollection(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("collection", "game_id=?", new String[]{String.valueOf(gameId)}) > 0;
    }

    // --------------------- Методы заметок ---------------------

    /**
     * Создаёт новую заметку к игре.
     */
    public boolean addNote(int gameId, String text) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", gameId);
        values.put("text", text);
        return db.insert("notes", null, values) != -1;
    }

    /**
     * Возвращает все заметки.
     */
    public Cursor getAllNotes() {
        return this.getReadableDatabase().rawQuery(
                "SELECT id, text, date FROM notes ORDER BY id DESC",
                null
        );
    }

    /**
     * Возвращает заметки конкретной игры.
     */
    public Cursor getNotesByGame(int gameId) {
        return this.getReadableDatabase().rawQuery(
                "SELECT id, text, date FROM notes WHERE game_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(gameId)}
        );
    }

    /**
     * Обновляет текст заметки.
     */
    public boolean updateNote(int noteId, String newText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("text", newText);
        return db.update("notes", values, "id=?", new String[]{String.valueOf(noteId)}) > 0;
    }

    /**
     * Удаляет заметку.
     */
    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("notes", "id=?", new String[]{String.valueOf(noteId)}) > 0;
    }

    // --------------------- Методы сессий ---------------------

    /**
     * Добавляет новую сыгранную сессию.
     */
    public boolean addSession(int gameId, String date, String players, String winner, String comment, int duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("game_id", gameId);
        values.put("date", date);
        values.put("players", players);
        values.put("winner", winner);
        values.put("comment", comment);
        values.put("duration", duration);
        return db.insert("sessions", null, values) != -1;
    }

    /**
     * Обновляет данные сессии.
     */
    public boolean updateSession(int sessionId, String players, String winner, String comment, int duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("players", players);
        values.put("winner", winner);
        values.put("comment", comment);
        values.put("duration", duration);
        return db.update("sessions", values, "id=?", new String[]{String.valueOf(sessionId)}) > 0;
    }

    /**
     * Удаляет запись сессии.
     */
    public boolean deleteSession(int sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("sessions", "id=?", new String[]{String.valueOf(sessionId)}) > 0;
    }

    /**
     * Возвращает одну сессию по её ID.
     */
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
            session = new Session(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("gameTitle")),
                    cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("players")),
                    cursor.getString(cursor.getColumnIndexOrThrow("winner")),
                    cursor.getString(cursor.getColumnIndexOrThrow("comment")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("duration"))
            );
        }

        cursor.close();
        db.close();
        return session;
    }

    /**
     * Возвращает все сессии всех игр.
     */
    public Cursor getAllSessions() {
        return this.getReadableDatabase().rawQuery(
                "SELECT s.id AS id, g.title AS gameTitle, s.date, s.players, s.winner, s.comment, s.duration " +
                        "FROM sessions s " +
                        "JOIN games g ON s.game_id = g.id " +
                        "ORDER BY s.date DESC",
                null
        );
    }

    // --------------------- Вспомогательные методы ---------------------

    /**
     * Преобразует строку курсора в объект Game.
     * Загружает нужную картинку по имени ресурса.
     */
    private Game mapCursorToGame(Cursor cursor) {
        String imageName = cursor.getString(cursor.getColumnIndexOrThrow("image_name"));

        int resId = context.getResources().getIdentifier(
                imageName,
                "drawable",
                context.getPackageName()
        );

        if (resId == 0) {
            resId = R.drawable.ic_game_placeholder;
        }

        return new Game(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("title")),
                cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                cursor.getInt(cursor.getColumnIndexOrThrow("players_min")),
                cursor.getInt(cursor.getColumnIndexOrThrow("players_max")),
                cursor.getInt(cursor.getColumnIndexOrThrow("duration")),
                cursor.getString(cursor.getColumnIndexOrThrow("description")),
                cursor.getString(cursor.getColumnIndexOrThrow("rules")),
                resId
        );
    }

    /**
     * Конструктор специально для тестов — создаёт in-memory БД.
     */
    public DatabaseHelper(Context context, boolean inMemory) {
        super(context, inMemory ? null : DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    /**
     * Вставляет игру для тестов и возвращает её ID.
     */
    public long insertGameForTest(Game game) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", game.getTitle());
        values.put("genre", game.getGenre());
        values.put("players_min", game.getPlayersMin());
        values.put("players_max", game.getPlayersMax());
        values.put("duration", game.getDuration());
        values.put("description", game.getDescription());
        values.put("rules", game.getRules());
        values.put("image_name", "");

        return db.insert("games", null, values);
    }
}