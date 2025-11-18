package com.example.gameshelf.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.gameshelf.R;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Session;

/**
 * Диалог редактирования сессии.
 * Позволяет менять игроков, победителя, комментарий и длительность.
 */
public class EditSessionDialogFragment extends DialogFragment {

    // Поля ввода
    private EditText editPlayers, editWinner, editComment, editDuration;
    // Кнопки
    private Button btnSave, btnCancel;
    // Работа с базой данных
    private DatabaseHelper dbHelper;
    // id редактируемой сессии
    private int sessionId;

    // Интерфейс для уведомления слушателя о том, что сессия обновлена
    private OnSessionUpdatedListener listener;
    public interface OnSessionUpdatedListener {
        void onSessionUpdated();
    }

    // Конструктор с обязательным id сессии
    public EditSessionDialogFragment(int sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * Создание диалога
     */
    @Nullable
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Создаём диалог
        Dialog dialog = new Dialog(getContext());
        // Подключаем layout
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_session, null);
        dialog.setContentView(view);

        // Создаём помощник для работы с базой данных
        dbHelper = new DatabaseHelper(getContext());

        // Находим все поля ввода и кнопки
        editPlayers = view.findViewById(R.id.editPlayers);
        editWinner = view.findViewById(R.id.editWinner);
        editComment = view.findViewById(R.id.editComment);
        editDuration = view.findViewById(R.id.editDuration);
        btnSave = view.findViewById(R.id.btnSaveSession);
        btnCancel = view.findViewById(R.id.btnCancelSession);

        // Загружаем текущие данные сессии в поля
        loadSessionData();

        // Настраиваем обработчики кнопок
        btnSave.setOnClickListener(v -> saveChanges()); // сохраняем изменения
        btnCancel.setOnClickListener(v -> dismiss());    // закрываем диалог

        return dialog;
    }

    /**
     * Загружаем данные сессии из базы и отображаем в полях
     */
    private void loadSessionData() {
        Session session = dbHelper.getSessionById(sessionId);
        if (session != null) {
            editPlayers.setText(session.getPlayers());
            editWinner.setText(session.getWinner());
            editComment.setText(session.getComment());
            editDuration.setText(String.valueOf(session.getDuration()));
        }
    }

    /**
     * Сохраняем изменения сессии в базу
     */
    private void saveChanges() {
        String players = editPlayers.getText().toString().trim();
        String winner = editWinner.getText().toString().trim();
        String comment = editComment.getText().toString().trim();
        int duration = 0;

        // Преобразуем длительность в число
        try {
            duration = Integer.parseInt(editDuration.getText().toString().trim());
        } catch (NumberFormatException ignored) {}

        // Обновляем сессию в базе
        boolean updated = dbHelper.updateSession(sessionId, players, winner, comment, duration);

        if (updated) {
            Toast.makeText(getContext(), "Изменения сохранены", Toast.LENGTH_SHORT).show();
            dismiss(); // закрываем диалог
            // уведомляем слушателя, если он есть
            if (listener != null) listener.onSessionUpdated();
        } else {
            Toast.makeText(getContext(), "Ошибка при сохранении", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Диалог по ширине занимает весь экран
     */
    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }
}
