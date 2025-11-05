package com.example.gameshelf;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.gameshelf.fragments.CatalogFragment;
import com.example.gameshelf.fragments.CollectionFragment;
import com.example.gameshelf.fragments.JournalFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Map<Integer, Fragment> fragmentMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Инициализируем Map с ID пунктов меню и соответствующими фрагментами
        fragmentMap = new HashMap<>();
        fragmentMap.put(R.id.nav_catalog, new CatalogFragment());
        fragmentMap.put(R.id.nav_collection, new CollectionFragment());
        fragmentMap.put(R.id.nav_journal, new JournalFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = fragmentMap.get(item.getItemId());
            if (fragment != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
                return true;
            }
            return false;
        });

        // По умолчанию показываем каталог
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_catalog);
        }
    }
}
