package com.example.gameshelf;

import android.os.Looper;
import android.widget.FrameLayout;

import androidx.fragment.app.FragmentActivity;

import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.fragments.JournalFragment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import android.database.Cursor;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class JournalFragmentTests {

    private FragmentActivity activity;
    private JournalFragment fragment;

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

        fragment = new JournalFragment();

        // Инициализируем dbHelper для тестов
        fragment.setDbHelperForTest(new DatabaseHelper(activity));

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(container.getId(), fragment, "journalFragment")
                .commitNow();

        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void testDeleteSession() {
        fragment.dbHelper.addSession(
                1, "2025-11-15", "Игрок1,Игрок2", "Игрок1", "Комментарий", 60);

        Cursor cursor = fragment.dbHelper.getAllSessions();
        cursor.moveToFirst();
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        cursor.close();

        boolean deleted = fragment.dbHelper.deleteSession(id);
        assertTrue("Сеанс должен быть удалён", deleted);
    }
}
