package com.example.gameshelf.dialog;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import com.example.gameshelf.R;

/**
 * Диалог редактирования заметки.
 * Позволяет редактировать текст заметки и возвращает результат через слушатель.
 */
public class EditNoteDialog extends DialogFragment {

    // Интерфейс слушателя для возврата обновлённого текста заметки
    public interface OnNoteUpdatedListener {
        void onNoteUpdated(String updatedText);
    }

    // Ключ для передачи исходного текста заметки в аргументах
    private static final String ARG_TEXT = "arg_text";
    private OnNoteUpdatedListener listener; // Слушатель обновления

    /**
     * Статический метод создания диалога с текстом и слушателем
     * @param text исходный текст заметки
     * @param listener слушатель обновления текста
     * @return новый экземпляр диалога
     */
    public static EditNoteDialog newInstance(String text, OnNoteUpdatedListener listener) {
        EditNoteDialog dialog = new EditNoteDialog();
        Bundle args = new Bundle();
        args.putString(ARG_TEXT, text);
        dialog.setArguments(args);        // передаём текст в аргументы
        dialog.setListener(listener);     // устанавливаем слушателя
        return dialog;
    }

    // Метод для подстановки слушателя
    public void setListener(OnNoteUpdatedListener listener) {
        this.listener = listener;
    }

    /**
     * Создание view диалога
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Подключаем layout диалога
        View view = inflater.inflate(R.layout.dialog_edit_note, container, false);

        // Находим элементы интерфейса
        EditText editText = view.findViewById(R.id.editNoteText);
        Button btnSave = view.findViewById(R.id.btnSave);

        // Если передан исходный текст, отображаем его в EditText
        if (getArguments() != null) {
            editText.setText(getArguments().getString(ARG_TEXT));
        }

        // Обработка кнопки "Сохранить"
        btnSave.setOnClickListener(v -> {
            if (listener != null) {
                // Отправляем обновлённый текст через слушателя
                listener.onNoteUpdated(editText.getText().toString().trim());
            }
            dismiss(); // закрываем диалог
        });

        return view;
    }
}
