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

public class GamesAdapter extends RecyclerView.Adapter<GamesAdapter.GameViewHolder> {

    private List<Game> games;
    private OnItemClickListener listener;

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
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.title.setText(game.getTitle());
        holder.genre.setText(game.getGenre());
        holder.players.setText(game.getPlayersMin() + "-" + game.getPlayersMax() + " игрока(ов)");
        holder.duration.setText(game.getDuration() + " мин.");

        // используем новый метод из Game
        holder.image.setImageResource(game.getImageResId(holder.itemView.getContext()));

        holder.itemView.setOnClickListener(v -> listener.onItemClick(game));
    }

    @Override
    public int getItemCount() { return games.size(); }

    public void updateList(List<Game> newList) {
        games = newList;
        notifyDataSetChanged();
    }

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
