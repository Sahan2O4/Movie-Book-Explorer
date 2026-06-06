package com.scu.moviebookexplorer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.models.Movie;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private final Context context;
    private final List<Movie> movieList;
    private final List<Movie> favoriteMovies;
    private final FirebaseFirestore db;

    public MovieAdapter(Context context, List<Movie> movieList, List<Movie> favoriteMovies) {
        this.context = context;
        this.movieList = movieList;
        this.favoriteMovies = favoriteMovies;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.title.setText(movie.getTitle());

        String posterUrl = movie.getFullPosterPath();

        Glide.with(context)
                .load(posterUrl)
                .placeholder(R.drawable.ic_baseline_image_24)
                .into(holder.poster);

        // Determine favorite status
        boolean isFav = favoriteMovies.contains(movie) || movie.isFavorite();
        movie.setFavorite(isFav);
        holder.buttonFavorite.setImageResource(isFav
                ? R.drawable.ic_baseline_check_24
                : R.drawable.ic_baseline_add_24);

        // add / remove favourite movies
        holder.buttonFavorite.setOnClickListener(v -> {
            if (movie.isFavorite()) {
                db.collection("favoriteMovies").document(String.valueOf(movie.getId()))
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            movie.setFavorite(false);
                            favoriteMovies.remove(movie);
                            holder.buttonFavorite.setImageResource(R.drawable.ic_baseline_add_24);
                            Toast.makeText(context, movie.getTitle() + " removed from favorites", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Error removing favorite", Toast.LENGTH_SHORT).show()
                        );
            } else {
                db.collection("favoriteMovies").document(String.valueOf(movie.getId()))
                        .set(movie)
                        .addOnSuccessListener(aVoid -> {
                            movie.setFavorite(true);
                            favoriteMovies.add(movie);
                            holder.buttonFavorite.setImageResource(R.drawable.ic_baseline_check_24);
                            Toast.makeText(context, movie.getTitle() + " added to favorites", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Error adding favorite", Toast.LENGTH_SHORT).show()
                        );
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final ImageView poster;
        final ImageButton buttonFavorite;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.movieTitle);
            poster = itemView.findViewById(R.id.moviePoster);
            buttonFavorite = itemView.findViewById(R.id.buttonFavorite);
        }
    }
}
