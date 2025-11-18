package com.example.gameshelf;

import android.os.Looper;
import android.widget.FrameLayout;

import androidx.fragment.app.FragmentActivity;

import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.fragments.CollectionFragment;
import com.example.gameshelf.models.Game;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CollectionFragmentTests {

    private FragmentActivity activity;
    private CollectionFragment fragment;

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

        fragment = new CollectionFragment();

        // in-memory база для чистого тестирования
        fragment.setDbHelperForTest(new DatabaseHelper(activity, true));

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(container.getId(), fragment, "collectionFragment")
                .commitNow();

        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void testDeleteGameFromCollection() {
        Game game = new Game(0, "Монополия", "Экономика", 2, 6, 90,"","", R.drawable.ic_game_placeholder);
        long realId = fragment.dbHelper.insertGameForTest(game);
        game.setId((int) realId);

        fragment.dbHelper.addToCollection(game);

        boolean removed = fragment.dbHelper.removeFromCollection(game.getId());
        assertTrue("Игра должна быть удалена", removed);

        Shadows.shadowOf(Looper.getMainLooper()).idle();

        List<Game> games = fragment.dbHelper.getCollectionGames();
        assertFalse("Игра должна быть удалена из коллекции", games.stream()
                .anyMatch(g -> g.getTitle().equals("Монополия")));
    }
}
