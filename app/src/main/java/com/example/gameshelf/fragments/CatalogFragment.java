package com.example.gameshelf.fragments;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AutoCompleteTextView;

import com.example.gameshelf.R;
import com.example.gameshelf.adapters.GamesAdapter;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Game;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Фрагмент каталога игр.
 * Отвечает за отображение списка игр, поиск, фильтры
 * и переход к экрану подробной информации.
 */
public class CatalogFragment extends Fragment {

    private RecyclerView recyclerView; // список игр
    private GamesAdapter adapter;      // адаптер для RecyclerView
    public DatabaseHelper dbHelper;    // доступ к базе данных
    private TextInputEditText searchField; // поле для поиска по названию
    private AutoCompleteTextView acGenre, acPlayers, acDuration; // фильтры

    // Значения фильтров по умолчанию
    private static final String DEFAULT_GENRE = "Любой";
    private static final String DEFAULT_PLAYERS = "Любое";
    private static final String DEFAULT_DURATION = "Любая";

    private String selectedGenre = DEFAULT_GENRE;
    private String selectedPlayers = DEFAULT_PLAYERS;
    private String selectedDuration = DEFAULT_DURATION;

    /**
     * Создаёт и возвращает разметку фрагмента.
     * Инициализирует UI, загрузку данных и обработчики событий.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_catalog, container, false);

        // Привязка элементов интерфейса
        searchField = view.findViewById(R.id.searchField);
        acGenre = view.findViewById(R.id.spinnerGenre);
        acPlayers = view.findViewById(R.id.spinnerPlayers);
        acDuration = view.findViewById(R.id.spinnerDuration);

        recyclerView = view.findViewById(R.id.recyclerGames);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Используем переданную БД или создаём новую
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(requireContext());
        }

        setupAutoCompleteFields(); // настройка фильтров

        // Создаём адаптер + обработчик клика по игре
        adapter = new GamesAdapter(getFilteredGames("", selectedGenre, selectedPlayers, selectedDuration), game -> {
            GameDetailFragment fragment = GameDetailFragment.newInstance(game, "catalog");
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerView.setAdapter(adapter);

        // Автообновление списка при вводе текста
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateList(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Обновляем список при выборе фильтров
        acGenre.setOnItemClickListener((parent, v, position, id) -> updateList());
        acPlayers.setOnItemClickListener((parent, v, position, id) -> updateList());
        acDuration.setOnItemClickListener((parent, v, position, id) -> updateList());

        return view;
    }

    /**
     * Вызывается при возвращении на экран.
     * Обновляет фильтры и перерисовывает список.
     */
    @Override
    public void onResume() {
        super.onResume();
        setupAutoCompleteFields();
        updateList();
    }

    /**
     * Настраивает выпадающие списки фильтров:
     * жанр, количество игроков и длительность.
     */
    private void setupAutoCompleteFields() {
        acGenre.setText("", false);
        acPlayers.setText("", false);
        acDuration.setText("", false);

        String[] genres = {"Любой", "Ассоциации", "Стратегия", "Карточная", "Приключения", "Пати-игра", "Кооперативная", "Экономика"};
        String[] players = {"Любое", "2", "3", "4", "5+"};
        String[] durations = {"Любая", "до 30", "31-60", "60+"};

        acGenre.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.dropdown_menu_popup_item, genres));
        acPlayers.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.dropdown_menu_popup_item, players));
        acDuration.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.dropdown_menu_popup_item, durations));

        acGenre.setText(DEFAULT_GENRE, false);
        acPlayers.setText(DEFAULT_PLAYERS, false);
        acDuration.setText(DEFAULT_DURATION, false);
    }

    /**
     * Обновляет список игр с учётом поиска и фильтров.
     */
    public void updateList() {
        selectedGenre = acGenre.getText() != null && !acGenre.getText().toString().isEmpty()
                ? acGenre.getText().toString() : DEFAULT_GENRE;

        selectedPlayers = acPlayers.getText() != null && !acPlayers.getText().toString().isEmpty()
                ? acPlayers.getText().toString() : DEFAULT_PLAYERS;

        selectedDuration = acDuration.getText() != null && !acDuration.getText().toString().isEmpty()
                ? acDuration.getText().toString() : DEFAULT_DURATION;

        String query = searchField.getText() != null ? searchField.getText().toString() : "";

        adapter.updateList(getFilteredGames(query, selectedGenre, selectedPlayers, selectedDuration));
    }

    /**
     * Выполняет SQL-запрос и возвращает список игр,
     * которые подходят под введённые фильтры.
     *
     * @param query текст поиска
     * @param genre выбранный жанр
     * @param players количество игроков
     * @param duration длительность
     */
    public List<Game> getFilteredGames(String query, String genre, String players, String duration) {
        List<Game> games = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder("SELECT id, title, genre, players_min, players_max, duration, description, rules, image_name FROM games WHERE 1=1");
        List<String> args = new ArrayList<>();

        // Поиск по названию
        if (!query.isEmpty()) {
            sql.append(" AND title LIKE ?");
            args.add("%" + query + "%");
        }

        // Фильтр: жанр
        if (!genre.equals(DEFAULT_GENRE)) {
            sql.append(" AND genre=?");
            args.add(genre);
        }

        // Фильтр: количество игроков
        if (!players.equals(DEFAULT_PLAYERS)) {
            if (players.equals("5+")) {
                sql.append(" AND players_max>=5");
            } else {
                sql.append(" AND players_min<=? AND players_max>=?");
                args.add(players);
                args.add(players);
            }
        }

        // Фильтр: длительность партии
        if (!duration.equals(DEFAULT_DURATION)) {
            switch (duration) {
                case "до 30": sql.append(" AND duration<=30"); break;
                case "31-60": sql.append(" AND duration BETWEEN 31 AND 60"); break;
                case "60+": sql.append(" AND duration>60"); break;
            }
        }

        // Выполнение запроса
        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));

        // Преобразуем строки в объекты Game
        while (cursor.moveToNext()) {
            String imageName = cursor.getString(8);
            int imageResId = 0;

            if (imageName != null && !imageName.isEmpty()) {
                imageResId = requireContext().getResources().getIdentifier(
                        imageName, "drawable", requireContext().getPackageName()
                );
            }
            if (imageResId == 0) imageResId = R.drawable.ic_game_placeholder;

            games.add(new Game(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getInt(3),
                    cursor.getInt(4),
                    cursor.getInt(5),
                    cursor.getString(6),
                    cursor.getString(7),
                    imageResId
            ));
        }

        cursor.close();
        return games;
    }

    /**
     * Позволяет передать кастомный DatabaseHelper (например, в тестах).
     */
    public void setDbHelper(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }
}