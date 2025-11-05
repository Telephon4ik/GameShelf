package com.example.gameshelf.dialog;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.gameshelf.R;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Game;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddSessionDialogFragment extends DialogFragment {

    private static final String ARG_GAME = "game_arg";
    private Game game;
    private DatabaseHelper dbHelper;

    private EditText playersField, winnerField, commentField, durationField;
    private Button btnAdd, btnCancel;

    public interface OnSessionAddedListener {
        void onSessionAdded();
    }

    private OnSessionAddedListener listener;
    public void setOnSessionAddedListener(OnSessionAddedListener listener) {
        this.listener = listener;
    }

    public static AddSessionDialogFragment newInstance(Game game) {
        AddSessionDialogFragment fragment = new AddSessionDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GAME, game);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            game = (Game) getArguments().getSerializable(ARG_GAME);
        }
        dbHelper = new DatabaseHelper(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_add_session, container, false);

        playersField = view.findViewById(R.id.editPlayers);
        winnerField = view.findViewById(R.id.editWinner);
        durationField = view.findViewById(R.id.editDuration);
        commentField = view.findViewById(R.id.editComment);
        btnAdd = view.findViewById(R.id.btnAddSession);
        btnCancel = view.findViewById(R.id.btnCancelSession);

        btnAdd.setOnClickListener(v -> {
            String players = playersField.getText().toString().trim();
            String winner = winnerField.getText().toString().trim();
            String durationStr = durationField.getText().toString().trim();
            String comment = commentField.getText().toString().trim();
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            if (players.isEmpty() || winner.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            int duration = Integer.parseInt(durationStr);

            boolean inserted = dbHelper.addSession(game.getId(), date, players, winner, comment, duration);
            Toast.makeText(getContext(),
                    inserted ? "Сессия добавлена" : "Ошибка при добавлении",
                    Toast.LENGTH_SHORT
            ).show();

            if (inserted && listener != null) {
                listener.onSessionAdded();
            }

            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

        return view;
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
}
