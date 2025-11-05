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

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.ViewHolder> {

    public interface OnGameClickListener {
        void onGameClick(Game game);
        void onDeleteClick(Game game, int position);
    }

    private final List<Game> games;
    private final OnGameClickListener listener;

    public CollectionAdapter(List<Game> games, OnGameClickListener listener) {
        this.games = games;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_collection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Game game = games.get(position);
        holder.title.setText(game.getTitle());
        holder.genre.setText(game.getGenre());
        holder.players.setText(game.getPlayersMin() + "-" + game.getPlayersMax() + " игрока(ов)");
        holder.duration.setText(game.getDuration() + " мин.");

        int imageResId = holder.itemView.getContext().getResources()
                .getIdentifier(game.getImageName(), "drawable", holder.itemView.getContext().getPackageName());

        if (imageResId != 0) {
            holder.image.setImageResource(imageResId);
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_foreground);
        }


        holder.itemView.setOnClickListener(v -> listener.onGameClick(game));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(game, position));
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    public void removeItem(int position) {
        games.remove(position);
        notifyItemRemoved(position);
    }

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
            // добавляем кнопку удаления прямо в item_collection.xml
            btnDelete = itemView.findViewById(R.id.btnDeleteCollection);
        }
    }
}
