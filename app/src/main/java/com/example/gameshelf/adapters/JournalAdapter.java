package com.example.gameshelf.adapters;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gameshelf.R;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Session;

import java.util.List;

/**
 * Адаптер для отображения сессий игр в журнале.
 * Поддерживает редактирование и удаление сессий.
 */
public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.SessionViewHolder> {

    private final Context context;
    private final List<Session> sessions;
    private final DatabaseHelper dbHelper;

    public JournalAdapter(Context context, List<Session> sessions) {
        this.context = context;
        this.sessions = sessions;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessions.get(position);

        // Заполняем данные сессии
        holder.textGame.setText(session.getGameTitle());
        holder.textDate.setText("Дата: " + session.getDate());
        holder.textPlayers.setText("Игроки: " + session.getPlayers());
        holder.textWinner.setText("Победитель: " + session.getWinner());
        holder.textComment.setText("Комментарий: " + session.getComment());
        holder.textDuration.setText("Длительность: " + session.getDuration() + " мин");

        // Обработчики кнопок редактирования и удаления
        holder.btnEdit.setOnClickListener(v -> showEditDialog(session, position));
        holder.btnDelete.setOnClickListener(v -> {
            boolean deleted = dbHelper.deleteSession(session.getId());
            if (deleted) {
                sessions.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Сессия удалена", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    /**
     * Показывает диалог редактирования сессии.
     */
    private void showEditDialog(Session session, int position) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_edit_session);

        EditText editPlayers = dialog.findViewById(R.id.editPlayers);
        EditText editWinner = dialog.findViewById(R.id.editWinner);
        EditText editComment = dialog.findViewById(R.id.editComment);
        EditText editDuration = dialog.findViewById(R.id.editDuration);
        Button btnSave = dialog.findViewById(R.id.btnSaveSession);
        Button btnCancel = dialog.findViewById(R.id.btnCancelSession);

        editPlayers.setText(session.getPlayers());
        editWinner.setText(session.getWinner());
        editComment.setText(session.getComment());
        editDuration.setText(String.valueOf(session.getDuration()));

        btnSave.setOnClickListener(v -> {
            String players = editPlayers.getText().toString();
            String winner = editWinner.getText().toString();
            String comment = editComment.getText().toString();
            int duration = 0;
            try {
                duration = Integer.parseInt(editDuration.getText().toString());
            } catch (NumberFormatException ignored) {}

            boolean updated = dbHelper.updateSession(session.getId(), players, winner, comment, duration);
            if (updated) {
                session.setPlayers(players);
                session.setWinner(winner);
                session.setComment(comment);
                session.setDuration(duration);
                notifyItemChanged(position);
                Toast.makeText(context, "Сессия обновлена", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Ошибка обновления", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    /** ViewHolder для сессии */
    public static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView textGame, textDate, textPlayers, textWinner, textComment, textDuration;
        ImageButton btnEdit, btnDelete;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            textGame = itemView.findViewById(R.id.text_game);
            textDate = itemView.findViewById(R.id.text_date);
            textPlayers = itemView.findViewById(R.id.text_players);
            textWinner = itemView.findViewById(R.id.text_winner);
            textComment = itemView.findViewById(R.id.text_comment);
            textDuration = itemView.findViewById(R.id.text_duration);
            btnEdit = itemView.findViewById(R.id.btnEditSession);
            btnDelete = itemView.findViewById(R.id.btnDeleteSession);
        }
    }
}
