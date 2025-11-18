package com.example.gameshelf.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gameshelf.R;
import com.example.gameshelf.models.Game;

import java.util.List;

/**
 * Адаптер для отображения игр, добавленных в коллекцию.
 * Поддерживает клики на карточку и удаление игры из коллекции.
 */
public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.ViewHolder> {

    /** Слушатель действий пользователя */
    public interface OnGameClickListener {
        void onGameClick(Game game);             // клик по игре
        void onDeleteClick(Game game, int position); // клик по кнопке удаления
    }

    private final List<Game> games;               // список игр в коллекции
    private final OnGameClickListener listener;   // слушатель кликов

    public CollectionAdapter(List<Game> games, OnGameClickListener listener) {
        this.games = games;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Создаём элемент списка из layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_collection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Game game = games.get(position);

        // Заполняем карточку данными
        holder.title.setText(game.getTitle());
        holder.genre.setText(game.getGenre());
        holder.players.setText(game.getPlayersMin() + "-" + game.getPlayersMax() + " игрока(ов)");
        holder.duration.setText(game.getDuration() + " мин.");
        holder.image.setImageResource(game.getImageResId());

        // Устанавливаем обработчики кликов
        holder.itemView.setOnClickListener(v -> listener.onGameClick(game));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(game, position));
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    /** Удаление элемента из списка и уведомление адаптера */
    public void removeItem(int position) {
        games.remove(position);
        notifyItemRemoved(position);
    }

    /** ViewHolder для отображения данных игры с кнопкой удаления */
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, genre, players, duration;
        ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.gameImage);
            title = itemView.findViewById(R.id.gameTitle);
            genre = itemView.findViewById(R.id.gameGenre);
            players = itemView.findViewById(R.id.gamePlayers);
            duration = itemView.findViewById(R.id.gameDuration);
            btnDelete = itemView.findViewById(R.id.btnDeleteCollection);
        }
    }
}
