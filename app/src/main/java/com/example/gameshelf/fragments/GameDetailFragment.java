package com.example.gameshelf.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gameshelf.R;
import com.example.gameshelf.database.DatabaseHelper;
import com.example.gameshelf.dialog.AddSessionDialogFragment;
import com.example.gameshelf.models.Game;

public class GameDetailFragment extends Fragment {

    private static final String ARG_GAME = "game_arg";
    private static final String ARG_SOURCE = "source_arg"; // "catalog" или "collection"

    private Game game;
    private String source;
    private DatabaseHelper dbHelper;

    public static GameDetailFragment newInstance(Game game, String source) {
        GameDetailFragment fragment = new GameDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GAME, game);
        args.putString(ARG_SOURCE, source);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            game = (Game) getArguments().getSerializable(ARG_GAME);
            source = getArguments().getString(ARG_SOURCE, "catalog");
        }
        dbHelper = new DatabaseHelper(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_game_detail, container, false);

        TextView title = view.findViewById(R.id.detailTitle);
        TextView genre = view.findViewById(R.id.detailGenre);
        TextView players = view.findViewById(R.id.detailPlayers);
        TextView duration = view.findViewById(R.id.detailDuration);
        TextView description = view.findViewById(R.id.detailDescription);
        TextView rules = view.findViewById(R.id.detailRules);
        ImageView image = view.findViewById(R.id.detailImage);

        Button addToCollection = view.findViewById(R.id.btnAddToCollection);
        Button btnViewNotes = view.findViewById(R.id.btnViewNotes);
        Button btnAddSession = view.findViewById(R.id.btnAddSession);

        // Заполняем поля
        if (game != null) {
            title.setText(game.getTitle());
            genre.setText(game.getGenre());
            players.setText("Игроков: " + game.getPlayersMin() + "–" + game.getPlayersMax());
            duration.setText("Длительность: " + game.getDuration() + " мин");
            description.setText(game.getDescription());
            rules.setText(game.getRules());

            if (game.getImageName() != null && !game.getImageName().isEmpty()) {
                int imageResId = requireContext()
                        .getResources()
                        .getIdentifier(game.getImageName(), "drawable", requireContext().getPackageName());
                image.setImageResource(imageResId != 0 ? imageResId : R.drawable.ic_game_placeholder);
            }
        }

        // Логика видимости кнопок по источнику
        if ("collection".equals(source)) {
            addToCollection.setVisibility(View.GONE);

            btnViewNotes.setVisibility(View.VISIBLE);
            btnViewNotes.setOnClickListener(v -> {
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new NotesFragment())
                        .addToBackStack(null)
                        .commit();
            });

            btnAddSession.setVisibility(View.VISIBLE);
            btnAddSession.setOnClickListener(v -> {
                AddSessionDialogFragment dialog = AddSessionDialogFragment.newInstance(game);
                dialog.show(getParentFragmentManager(), "AddSessionDialog");
            });

        } else { // source == "catalog"
            addToCollection.setVisibility(View.VISIBLE);
            addToCollection.setOnClickListener(v -> {
                boolean inserted = dbHelper.addToCollection(game);
                Toast.makeText(getContext(),
                        inserted ? "Игра добавлена в коллекцию" : "Игра уже в коллекции",
                        Toast.LENGTH_SHORT
                ).show();
            });

            btnViewNotes.setVisibility(View.GONE);
            btnAddSession.setVisibility(View.GONE);
        }

        return view;
    }
}
