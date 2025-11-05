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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.text.TextWatcher;
import android.text.Editable;

import com.example.gameshelf.R;
import com.example.gameshelf.adapters.GamesAdapter;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Game;

import java.util.ArrayList;
import java.util.List;

public class CatalogFragment extends Fragment {

    private RecyclerView recyclerView;
    private GamesAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText searchField;
    private Spinner spinnerGenre, spinnerPlayers, spinnerDuration;

    private String selectedGenre = "Любой";
    private String selectedPlayers = "Любое";
    private String selectedDuration = "Любая";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_catalog, container, false);

        searchField = view.findViewById(R.id.searchField);
        spinnerGenre = view.findViewById(R.id.spinnerGenre);
        spinnerPlayers = view.findViewById(R.id.spinnerPlayers);
        spinnerDuration = view.findViewById(R.id.spinnerDuration);
        recyclerView = view.findViewById(R.id.recyclerGames);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());

        // Настройка спиннеров
        setupSpinners();

        // Первичная загрузка
        List<Game> gameList = getFilteredGames("", selectedGenre, selectedPlayers, selectedDuration);
        adapter = new GamesAdapter(gameList, game -> {
            GameDetailFragment fragment = GameDetailFragment.newInstance(game, "catalog");
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setAdapter(adapter);

        // Поиск
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Слушатели фильтров
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                updateList();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerGenre.setOnItemSelectedListener(listener);
        spinnerPlayers.setOnItemSelectedListener(listener);
        spinnerDuration.setOnItemSelectedListener(listener);

        return view;
    }

    private void setupSpinners() {
        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Любой", "Ассоциации", "Стратегия", "Карточная", "Приключения", "Пати-игра", "Кооперативная", "Экономика"});
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);

        ArrayAdapter<String> playersAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Любое", "2", "3", "4", "5+"});
        playersAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPlayers.setAdapter(playersAdapter);

        ArrayAdapter<String> durationAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Любая", "до 30", "31-60", "60+"});
        durationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDuration.setAdapter(durationAdapter);
    }

    private void updateList() {
        selectedGenre = spinnerGenre.getSelectedItem().toString();
        selectedPlayers = spinnerPlayers.getSelectedItem().toString();
        selectedDuration = spinnerDuration.getSelectedItem().toString();

        String query = searchField.getText().toString();
        adapter.updateList(getFilteredGames(query, selectedGenre, selectedPlayers, selectedDuration));
    }

    private List<Game> getFilteredGames(String query, String genre, String players, String duration) {
        List<Game> games = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder("SELECT id, title, genre, players_min, players_max, duration, description, rules, image_name FROM games WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (!query.isEmpty()) {
            sql.append(" AND title LIKE ?");
            args.add("%" + query + "%");
        }

        if (!genre.equals("Любой")) {
            sql.append(" AND genre = ?");
            args.add(genre);
        }

        if (!players.equals("Любое")) {
            if (players.equals("5+")) {
                sql.append(" AND players_max >= 5");
            } else {
                sql.append(" AND players_min <= ? AND players_max >= ?");
                args.add(players);
                args.add(players);
            }
        }

        if (!duration.equals("Любая")) {
            switch (duration) {
                case "до 30":
                    sql.append(" AND duration <= 30");
                    break;
                case "31-60":
                    sql.append(" AND duration BETWEEN 31 AND 60");
                    break;
                case "60+":
                    sql.append(" AND duration > 60");
                    break;
            }
        }

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        while (cursor.moveToNext()) {
            games.add(new Game(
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
        }
        cursor.close();
        return games;
    }
}
