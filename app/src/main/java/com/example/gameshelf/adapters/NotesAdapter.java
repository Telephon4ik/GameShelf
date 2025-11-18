package com.example.gameshelf.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gameshelf.R;
import com.example.gameshelf.models.Note;

import java.util.List;

/**
 * Адаптер для отображения заметок.
 * Поддерживает редактирование и удаление заметки через интерфейс OnNoteActionListener.
 */
public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    /** Интерфейс для обработки действий с заметкой */
    public interface OnNoteActionListener {
        void onEdit(Note note);
        void onDelete(Note note);
    }

    private List<Note> notes;
    private final OnNoteActionListener listener;

    public NotesAdapter(List<Note> notes, OnNoteActionListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.text.setText(note.getText());

        // Клики по кнопкам редактирования и удаления заметки
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(note));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(note));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    /** Позволяет обновить список заметок (например, после фильтрации или изменения данных) */
    public void updateList(List<Note> newNotes) {
        notes = newNotes;
        notifyDataSetChanged();
    }

    /** ViewHolder для отдельной заметки */
    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        ImageButton btnEdit, btnDelete;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.noteText);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
