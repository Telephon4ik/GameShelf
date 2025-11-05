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

    private RecyclerView recyclerView;
    private JournalAdapter adapter;
    private List<Session> sessionList;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_journal, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewJournal);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());
        sessionList = new ArrayList<>();

        loadSessions();

        adapter = new JournalAdapter(getContext(), sessionList);
        recyclerView.setAdapter(adapter);

        return view;
    }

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

                while (cursor.moveToNext()) {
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

            cursor.close();
        }
    }
}
