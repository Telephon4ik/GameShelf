package com.example.gameshelf;

import android.os.Looper;
import android.widget.FrameLayout;

import androidx.fragment.app.FragmentActivity;

import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.fragments.GameDetailFragment;
import com.example.gameshelf.models.Game;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GameDetailFragmentTests {

    private FragmentActivity activity;
    private GameDetailFragment fragment;
    private DatabaseHelper testDb;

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

        testDb = new DatabaseHelper(activity, true); // in-memory база для тестов

        Game game = new Game(1,"Эволюция","Стратегия",2,4,60,"Описание","Правила", R.drawable.ic_game_placeholder);

        fragment = GameDetailFragment.newInstance(game,"catalog");
        fragment.setDbHelperForTest(testDb);

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(container.getId(), fragment, "gameDetailFragment")
                .commitNow();

        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
    @Test
    public void testCatalogVsCollectionUI() {
        assertEquals("catalog", fragment.source);

        Game game = new Game(1,"Эволюция","Стратегия",2,4,60,"Описание","Правила", R.drawable.ic_game_placeholder);
        GameDetailFragment collectionFragment = GameDetailFragment.newInstance(game,"collection");
        collectionFragment.setDbHelperForTest(testDb);

        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, collectionFragment, "gameDetailFragment")
                .commitNow();

        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals("collection", collectionFragment.source);
    }
}
