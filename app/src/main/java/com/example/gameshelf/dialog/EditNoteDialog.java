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


public class EditNoteDialog extends DialogFragment {

    public interface OnNoteUpdatedListener {
        void onNoteUpdated(String updatedText);
    }

    private static final String ARG_TEXT = "arg_text";
    private OnNoteUpdatedListener listener;

    public static EditNoteDialog newInstance(String text, OnNoteUpdatedListener listener) {
        EditNoteDialog dialog = new EditNoteDialog();
        Bundle args = new Bundle();
        args.putString(ARG_TEXT, text);
        dialog.setArguments(args);
        dialog.setListener(listener);
        return dialog;
    }

    public void setListener(OnNoteUpdatedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_edit_note, container, false);
        EditText editText = view.findViewById(R.id.editNoteText);
        Button btnSave = view.findViewById(R.id.btnSave);

        if (getArguments() != null) {
            editText.setText(getArguments().getString(ARG_TEXT));
        }

        btnSave.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNoteUpdated(editText.getText().toString().trim());
            }
            dismiss();
        });

        return view;
    }
}
