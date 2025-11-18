package com.example.gameshelf;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import androidx.fragment.app.FragmentActivity;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.fragments.CatalogFragment;
import com.example.gameshelf.models.Game;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CatalogFragmentTests {

    private CatalogFragment fragment;
    private FragmentActivity activity;
    private DatabaseHelper dbHelper;

    @Before
    public void setUp() {
        activity = Robolectric.buildActivity(FragmentActivity.class)
                .create()
                .start()
                .resume()
                .visible()
                .get();

        // Создаём FrameLayout-контейнер для фрагментов
        FrameLayout container = new FrameLayout(activity);
        container.setId(R.id.fragment_container); // должен совпадать с id в openGameDetail()
        activity.setContentView(container);

        // Создаём базу через контекст activity
        dbHelper = new DatabaseHelper(activity);

        // Создаём фрагмент
        fragment = new CatalogFragment();
        fragment.setDbHelper(dbHelper);

        // Добавляем фрагмент в контейнер
        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragment_container, fragment, "catalogFragment")
                .commitNow();
    }

    @Test
    public void testFilterByGenre() {
        AutoCompleteTextView genreFilter = fragment.getView().findViewById(R.id.spinnerGenre);
        genreFilter.setText("Стратегия", false);
        fragment.updateList();

        List<Game> displayedGames = fragment.getFilteredGames("", "Стратегия", "Любое", "Любая");
        assertTrue(displayedGames.stream().allMatch(g -> g.getGenre().equals("Стратегия")));
    }

    @Test
    public void testFilterByDuration() {
        AutoCompleteTextView durationFilter = fragment.getView().findViewById(R.id.spinnerDuration);
        durationFilter.setText("60+", false);
        fragment.updateList();

        List<Game> displayedGames = fragment.getFilteredGames("", "Любой", "Любое", "60+");
        assertTrue(displayedGames.stream().allMatch(g -> g.getDuration() >= 60));
    }

    @Test
    public void testFilterByPlayers() {
        AutoCompleteTextView playersFilter = fragment.getView().findViewById(R.id.spinnerPlayers);
        playersFilter.setText("4", false);
        fragment.updateList();

        List<Game> displayedGames = fragment.getFilteredGames("", "Любой", "4", "Любая");
        assertTrue(displayedGames.stream().allMatch(g -> g.getPlayersMin() <= 4 && g.getPlayersMax() >= 4));
    }

    @Test
    public void testSearchByName() {
        EditText searchField = fragment.getView().findViewById(R.id.searchField);
        searchField.setText("Свинтус");
        fragment.updateList();

        List<Game> displayedGames = fragment.getFilteredGames("Свинтус", "Любой", "Любое", "Любая");
        assertEquals(1, displayedGames.size());
        assertEquals("Свинтус", displayedGames.get(0).getTitle());
    }

    @After
    public void tearDown() {
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
