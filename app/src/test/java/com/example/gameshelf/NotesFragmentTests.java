package com.example.gameshelf;

import android.os.Looper;
import android.widget.FrameLayout;

import androidx.fragment.app.FragmentActivity;

import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.fragments.NotesFragment;
import com.example.gameshelf.models.Note;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import android.database.Cursor;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NotesFragmentTests {

    private FragmentActivity activity;
    private NotesFragment fragment;

    @Before
    public void setUp() {
        activity = Robolectric.buildActivity(FragmentActivity.class)
                .create()
                .start()
                .resume()
                .visible()
                .get();

        FrameLayout container = new FrameLayout(activity);
        container.setId(R.id.fragment_container);
        activity.setContentView(container);

        fragment = new NotesFragment();

        // Подменяем dbHelper на in-memory или обычную тестовую базу
        fragment.setDbHelperForTest(new DatabaseHelper(activity, true));

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(container.getId(), fragment, "notesFragment")
                .commitNow();

        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void testAddNote() {
        Note note = new Note(1, "Новая заметка");
        boolean inserted = fragment.dbHelper.addNote(note.getId(), note.getText());
        assertTrue("Заметка должна быть добавлена", inserted);

        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Cursor cursor = fragment.dbHelper.getAllNotes();
        assertTrue("Заметка должна присутствовать в базе", cursor.moveToFirst());
        cursor.close();
    }

    @Test
    public void testDeleteNote() {
        fragment.dbHelper.addNote(1, "Удаляемая заметка");

        Cursor cursor = fragment.dbHelper.getAllNotes();
        cursor.moveToFirst();
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        cursor.close();

        boolean deleted = fragment.dbHelper.deleteNote(id);
        assertTrue("Заметка должна быть удалена", deleted);

        Cursor cursorCheck = fragment.dbHelper.getAllNotes();
        assertFalse("База должна быть пустой после удаления", cursorCheck.moveToFirst());
        cursorCheck.close();
    }
}
