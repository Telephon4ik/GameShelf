package com.example.gameshelf;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.os.Bundle;
import com.example.gameshelf.fragments.CatalogFragment;
import com.example.gameshelf.fragments.CollectionFragment;
import com.example.gameshelf.fragments.JournalFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Главная активность приложения.
 * Отвечает за отображение нижнего меню и переключение
 * между тремя основными экранами (фрагментами).
 */
public class MainActivity extends AppCompatActivity {

    /** Нижняя панель навигации, позволяющая выбирать разделы приложения. */
    private BottomNavigationView bottomNavigationView;

    /**
     * Стартовый метод активности.
     * Инициализирует интерфейс, настраивает навигацию и
     * открывает главный экран при первом запуске.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Получаем ссылку на нижнее меню навигации
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Обрабатываем выбор пунктов меню
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            // Определяем, какой фрагмент нужно открыть
            int itemId = item.getItemId();
            if (itemId == R.id.nav_catalog) {
                selectedFragment = new CatalogFragment();
            } else if (itemId == R.id.nav_collection) {
                selectedFragment = new CollectionFragment();
            } else if (itemId == R.id.nav_journal) {
                selectedFragment = new JournalFragment();
            }

            // Если фрагмент найден — заменяем текущий
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }

            return false;
        });

        // При первом запуске показываем каталог игр
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CatalogFragment())
                    .commit();
        }
    }
}