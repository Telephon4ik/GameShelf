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

/**
 * Диалог для добавления игровой сессии.
 * Пользователь вводит: участников, победителя, комментарий и длительность.
 */
public class AddSessionDialogFragment extends DialogFragment {

    // Ключ для передачи объекта Game через аргументы фрагмента
    private static final String ARG_GAME = "game_arg";

    private Game game; // текущая игра, для которой создаём сессию
    private DatabaseHelper dbHelper; // доступ к базе данных

    private EditText playersField, winnerField, commentField, durationField; // поля ввода
    private Button btnAdd, btnCancel; // кнопки

    // Интерфейс для уведомления других компонентов, что сессия добавлена
    public interface OnSessionAddedListener {
        void onSessionAdded();
    }

    private OnSessionAddedListener listener; // ссылка на объект, который слушает добавление сессии
    public void setOnSessionAddedListener(OnSessionAddedListener listener) {
        this.listener = listener;
    }

    /**
     * Создание нового экземпляра фрагмента с передачей объекта игры
     */
    public static AddSessionDialogFragment newInstance(Game game) {
        AddSessionDialogFragment fragment = new AddSessionDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GAME, game); // сохраняем игру в аргументы
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Получаем игру из аргументов, если они есть
        if (getArguments() != null) {
            game = (Game) getArguments().getSerializable(ARG_GAME);
        }

        // Создаём помощник для работы с базой данных
        dbHelper = new DatabaseHelper(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Подключаем layout диалога
        View view = inflater.inflate(R.layout.dialog_add_session, container, false);

        // Находим все поля ввода и кнопки по id
        playersField = view.findViewById(R.id.editPlayers);
        winnerField = view.findViewById(R.id.editWinner);
        durationField = view.findViewById(R.id.editDuration);
        commentField = view.findViewById(R.id.editComment);
        btnAdd = view.findViewById(R.id.btnAddSession);
        btnCancel = view.findViewById(R.id.btnCancelSession);

        // Настраиваем обработчики кнопок
        btnAdd.setOnClickListener(v -> addSession()); // при нажатии на "Добавить" вызываем отдельный метод
        btnCancel.setOnClickListener(v -> dismiss()); // при "Отмена" закрываем диалог

        return view;
    }

    /**
     * Логика добавления сессии: считываем данные, проверяем их, добавляем в БД
     */
    private void addSession() {
        String players = playersField.getText().toString().trim(); // игроки
        String winner = winnerField.getText().toString().trim();   // победитель
        String durationStr = durationField.getText().toString().trim(); // длительность
        String comment = commentField.getText().toString().trim(); // комментарий

        // Текущая дата для записи сессии
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Проверяем, что обязательные поля заполнены
        if (players.isEmpty() || winner.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationStr); // преобразуем длительность в число
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Неверная длительность", Toast.LENGTH_SHORT).show();
            return;
        }

        // Добавляем сессию в базу данных
        boolean inserted = dbHelper.addSession(game.getId(), date, players, winner, comment, duration);

        // Показываем сообщение пользователю о результате
        Toast.makeText(getContext(),
                inserted ? "Сессия добавлена" : "Ошибка при добавлении",
                Toast.LENGTH_SHORT
        ).show();

        // Если добавление прошло успешно и есть слушатель — уведомляем его
        if (inserted && listener != null) {
            listener.onSessionAdded();
        }

        // Закрываем диалог
        dismiss();
    }

    /**
     * Делаем диалог на весь экран по ширине
     */
    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }
}
