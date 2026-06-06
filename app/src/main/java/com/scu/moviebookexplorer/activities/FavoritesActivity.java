package com.scu.moviebookexplorer.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.adapters.MovieAdapter;
import com.scu.moviebookexplorer.models.Movie;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter adapter;
    private List<Movie> favoriteMovies;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        favoriteMovies = new ArrayList<>();
        adapter = new MovieAdapter(this, favoriteMovies, favoriteMovies); // Use same list for adapter
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadFavoritesFromFirebase();
    }

    /** Load favorite movies dynamically from Firebase */
    private void loadFavoritesFromFirebase() {
        db.collection("favoriteMovies")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        favoriteMovies.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Movie movie = doc.toObject(Movie.class);

                            // Ensure posterPath has TMDB URL
                            String poster = movie.getPosterPath();
                            if (poster != null && !poster.startsWith("http")) {
                                movie.setPosterPath("https://image.tmdb.org/t/p/w500" + poster);
                            }

                            movie.setFavorite(true);
                            favoriteMovies.add(movie);
                        }

                        if (favoriteMovies.isEmpty()) {
                            Toast.makeText(this, "No favorite movies yet.", Toast.LENGTH_SHORT).show();
                        }

                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
