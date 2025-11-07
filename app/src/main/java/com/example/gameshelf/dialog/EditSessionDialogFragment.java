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

public class EditSessionDialogFragment extends DialogFragment {

    private EditText editPlayers, editWinner, editComment, editDuration;
    private Button btnSave, btnCancel;
    private DatabaseHelper dbHelper;
    private int sessionId;
    private OnSessionUpdatedListener listener;

    // Интерфейс для обновления списка в JournalFragment после сохранения
    public interface OnSessionUpdatedListener {
        void onSessionUpdated();
    }

    public EditSessionDialogFragment(int sessionId) {
        this.sessionId = sessionId;
    }

    @Nullable
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_session, null);
        dialog.setContentView(view);

        dbHelper = new DatabaseHelper(getContext());

        editPlayers = view.findViewById(R.id.editPlayers);
        editWinner = view.findViewById(R.id.editWinner);
        editComment = view.findViewById(R.id.editComment);
        editDuration = view.findViewById(R.id.editDuration);
        btnSave = view.findViewById(R.id.btnSaveSession);
        btnCancel = view.findViewById(R.id.btnCancelSession);

        loadSessionData();

        btnSave.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> dismiss());

        return dialog;
    }

    private void loadSessionData() {
        Session session = dbHelper.getSessionById(sessionId);
        if (session != null) {
            editPlayers.setText(session.getPlayers());
            editWinner.setText(session.getWinner());
            editComment.setText(session.getComment());
            editDuration.setText(String.valueOf(session.getDuration()));
        }
    }

    private void saveChanges() {
        String players = editPlayers.getText().toString().trim();
        String winner = editWinner.getText().toString().trim();
        String comment = editComment.getText().toString().trim();
        int duration = 0;

        try {
            duration = Integer.parseInt(editDuration.getText().toString().trim());
        } catch (NumberFormatException ignored) {}

        boolean updated = dbHelper.updateSession(sessionId, players, winner, comment, duration);

        if (updated) {
            Toast.makeText(getContext(), "Изменения сохранены", Toast.LENGTH_SHORT).show();
            dismiss();
            if (listener != null) listener.onSessionUpdated();
        } else {
            Toast.makeText(getContext(), "Ошибка при сохранении", Toast.LENGTH_SHORT).show();
        }
    }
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
    public void setOnSessionUpdatedListener(OnSessionUpdatedListener listener) {
        this.listener = listener;
    }
}
