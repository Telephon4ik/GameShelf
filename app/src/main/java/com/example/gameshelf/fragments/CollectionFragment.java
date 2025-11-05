package com.example.gameshelf.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.gameshelf.R;
import com.example.gameshelf.adapters.CollectionAdapter;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.models.Game;

import java.util.ArrayList;
import java.util.List;

public class CollectionFragment extends Fragment {

    private RecyclerView recyclerView;
    private CollectionAdapter adapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_collection, container, false);
        recyclerView = view.findViewById(R.id.recycler_collection);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dbHelper = new DatabaseHelper(getContext());
        loadCollection();

        return view;
    }

    private void loadCollection() {
        List<Game> collectionList = dbHelper.getCollectionGames(); // метод вернет список Game

        if (collectionList.isEmpty()) {
            Toast.makeText(getContext(), "Коллекция пуста", Toast.LENGTH_SHORT).show();
        }

        adapter = new CollectionAdapter(collectionList, new CollectionAdapter.OnGameClickListener() {
            @Override
            public void onGameClick(Game game) {
                if (getActivity() != null) {
                    GameDetailFragment detailFragment = GameDetailFragment.newInstance(game, "collection");
                    getActivity().getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_container, detailFragment)
                            .addToBackStack(null)
                            .commit();
                }
            }

            @Override
            public void onDeleteClick(Game game, int position) {
                boolean removed = dbHelper.removeFromCollection(game.getId());
                if (removed) {
                    adapter.removeItem(position);
                    Toast.makeText(getContext(), "Игра удалена из коллекции", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                }
            }
        });

        recyclerView.setAdapter(adapter);
    }
}
