package com.example.gameshelf.fragments;

import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.gameshelf.R;
import com.example.gameshelf.adapters.NotesAdapter;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.dialog.EditNoteDialog;
import com.example.gameshelf.models.Game;
import com.example.gameshelf.models.Note; // <-- добавляем импорт

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment implements NotesAdapter.OnNoteActionListener {

    private Game game;
    private DatabaseHelper dbHelper;
    private NotesAdapter adapter;
    private RecyclerView recyclerView;
    private EditText editNote;
    private Button btnAdd;

    private List<Note> notesList = new ArrayList<>();

    public static NotesFragment newInstance(@Nullable Game game) {
        NotesFragment fragment = new NotesFragment();
        Bundle args = new Bundle();
        if (game != null) args.putSerializable("game_arg", game);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            game = (Game) getArguments().getSerializable("game_arg");
        }
        dbHelper = new DatabaseHelper(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        recyclerView = view.findViewById(R.id.recycler_notes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        editNote = view.findViewById(R.id.edit_note);
        btnAdd = view.findViewById(R.id.btn_add_note);

        adapter = new NotesAdapter(notesList, this);
        recyclerView.setAdapter(adapter);

        loadNotes();

        btnAdd.setOnClickListener(v -> {
            String text = editNote.getText().toString().trim();
            if (text.isEmpty()) return;

            boolean inserted = dbHelper.addNote(game != null ? game.getId() : 0, text);
            if (inserted) {
                editNote.setText("");
                loadNotes();
                Toast.makeText(getContext(), "Заметка добавлена", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Ошибка при добавлении", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadNotes() {
        notesList.clear();
        Cursor cursor = game != null ? dbHelper.getNotesByGame(game.getId()) : dbHelper.getAllNotes();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String text = cursor.getString(cursor.getColumnIndexOrThrow("text"));
                notesList.add(new Note(id, text));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEdit(Note note) {
        EditNoteDialog dialog = EditNoteDialog.newInstance(note.getText(), updatedText -> {
            if (dbHelper.updateNote(note.getId(), updatedText)) {
                loadNotes();
            }
        });
        dialog.show(getParentFragmentManager(), "editNote");
    }

    @Override
    public void onDelete(Note note) {
        if (dbHelper.deleteNote(note.getId())) {
            loadNotes();
        }
    }
}
