package com.example.gameshelf.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gameshelf.R;
import com.example.gameshelf.models.Game;

import java.util.List;

/**
 * Адаптер для отображения списка игр в RecyclerView.
 * Поддерживает клики на элементы и обновление списка при фильтрах или поиске.
 */
public class GamesAdapter extends RecyclerView.Adapter<GamesAdapter.GameViewHolder> {

    private List<Game> games;                // текущий список игр
    private OnItemClickListener listener;    // слушатель клика

    /** Интерфейс для обработки клика по игре */
    public interface OnItemClickListener {
        void onItemClick(Game game);
    }

    public GamesAdapter(List<Game> games, OnItemClickListener listener) {
        this.games = games;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Создаём карточку игры из layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);

        // Заполняем поля карточки данными игры
        holder.title.setText(game.getTitle());
        holder.genre.setText(game.getGenre());
        holder.players.setText(game.getPlayersMin() + "-" + game.getPlayersMax() + " игрока(ов)");
        holder.duration.setText(game.getDuration() + " мин.");
        holder.image.setImageResource(game.getImageResId());

        // Клик по карточке
        holder.itemView.setOnClickListener(v -> listener.onItemClick(game));
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    /** Обновление списка игр (например после фильтров или поиска) */
    public void updateList(List<Game> newList) {
        games = newList;
        notifyDataSetChanged();
    }

    /** ViewHolder для отображения данных одной игры */
    static class GameViewHolder extends RecyclerView.ViewHolder {
        TextView title, genre, players, duration;
        ImageView image;

        GameViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.gameTitle);
            genre = itemView.findViewById(R.id.gameGenre);
            players = itemView.findViewById(R.id.gamePlayers);
            duration = itemView.findViewById(R.id.gameDuration);
            image = itemView.findViewById(R.id.gameImage);
        }
    }
}
