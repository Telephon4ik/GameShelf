package com.example.gameshelf.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gameshelf.R;
import com.example.gameshelf.adapters.JournalAdapter;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Session;

import java.util.ArrayList;
import java.util.List;

public class JournalFragment extends Fragment {

    private RecyclerView recyclerView; // список сессий
    private JournalAdapter adapter;    // адаптер для RecyclerView
    private List<Session> sessionList; // список объектов Session
    public DatabaseHelper dbHelper;    // доступ к БД

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Создание интерфейса фрагмента
        View view = inflater.inflate(R.layout.fragment_journal, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewJournal);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext())); // вертикальный список

        // Если dbHelper ещё не подменён (не тест), создаём обычный
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(getContext());
        }

        sessionList = new ArrayList<>();
        loadSessions(); // загружаем данные сессий из БД

        adapter = new JournalAdapter(getContext(), sessionList);
        recyclerView.setAdapter(adapter); // связываем адаптер с RecyclerView

        return view;
    }

    /**
     * Загружает все игровые сессии из БД в список sessionList.
     * Использует курсор для чтения полей id, gameTitle, date, players, winner, comment, duration.
     */
    private void loadSessions() {
        var cursor = dbHelper.getAllSessions();
        if (cursor != null) {
            int idxId = cursor.getColumnIndex("id");
            int idxGameTitle = cursor.getColumnIndex("gameTitle");
            int idxDate = cursor.getColumnIndex("date");
            int idxPlayers = cursor.getColumnIndex("players");
            int idxWinner = cursor.getColumnIndex("winner");
            int idxComment = cursor.getColumnIndex("comment");
            int idxDuration = cursor.getColumnIndex("duration");

            if (idxId >= 0 && idxGameTitle >= 0 && idxDate >= 0 && idxPlayers >= 0 &&
                    idxWinner >= 0 && idxComment >= 0 && idxDuration >= 0) {

                while (cursor.moveToNext()) { // построчно читаем данные
                    int id = cursor.getInt(idxId);
                    String gameTitle = cursor.getString(idxGameTitle);
                    String date = cursor.getString(idxDate);
                    String players = cursor.getString(idxPlayers);
                    String winner = cursor.getString(idxWinner);
                    String comment = cursor.getString(idxComment);
                    int duration = cursor.getInt(idxDuration);

                    sessionList.add(new Session(id, gameTitle, date, players, winner, comment, duration));
                }
            }
            cursor.close(); // закрываем курсор
        }
    }

    /**
     * Подмена dbHelper для тестирования.
     */
    public void setDbHelperForTest(DatabaseHelper helper) {
        this.dbHelper = helper;
    }
}