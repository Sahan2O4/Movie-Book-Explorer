package com.scu.moviebookexplorer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.adapters.MovieAdapter;
import com.scu.moviebookexplorer.models.Movie;
import com.scu.moviebookexplorer.models.MovieResponse;
import com.scu.moviebookexplorer.utils.APIClient;
import com.scu.moviebookexplorer.utils.APIInterface;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieSearchActivity extends AppCompatActivity {

    private SearchView searchInput;
    private Button buttonFavorites;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;

    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private List<Movie> favoriteMovies;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_search);

        searchInput = findViewById(R.id.searchViewMovies);
        buttonFavorites = findViewById(R.id.buttonFavorites);
        recyclerView = findViewById(R.id.recyclerViewMovies);
        progressBar = findViewById(R.id.progressBar);

        movieList = new ArrayList<>();
        favoriteMovies = new ArrayList<>();
        movieAdapter = new MovieAdapter(this, movieList, favoriteMovies);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);

        //connection to firebase

        db = FirebaseFirestore.getInstance();
        loadFavoritesFromFirebase();

        // Load popular movies on start
        loadPopularMovies();

        // Search listener
        searchInput.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    fetchMovies(query);
                } else {
                    Toast.makeText(MovieSearchActivity.this, "Enter a search term", Toast.LENGTH_SHORT).show();
                }
                searchInput.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        // View Favorites button listener
        buttonFavorites.setOnClickListener(v -> {
            if (favoriteMovies.isEmpty()) {
                Toast.makeText(MovieSearchActivity.this, "No favorite movies yet.", Toast.LENGTH_SHORT).show();
            } else {
                // Launch FavoritesActivity
                Intent intent = new Intent(MovieSearchActivity.this, FavoritesActivity.class);
                intent.putExtra("favorites", new ArrayList<>(favoriteMovies));
                startActivity(intent);
            }
        });
    }

    /** Load favorite movies from Firebase */
    private void loadFavoritesFromFirebase() {
        db.collection("favoriteMovies")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        favoriteMovies.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Movie movie = doc.toObject(Movie.class);
                            movie.setFavorite(true);
                            favoriteMovies.add(movie);
                        }
                        markFavorites();
                        movieAdapter.notifyDataSetChanged();
                    }
                });
    }

    /** Fetch movies by search query */
    private void fetchMovies(String query) {
        progressBar.setVisibility(View.VISIBLE);

        APIInterface apiInterface = APIClient.getMovieClient().create(APIInterface.class);
        Call<MovieResponse> call = apiInterface.searchMovies(query);

        call.enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(@NonNull Call<MovieResponse> call, @NonNull Response<MovieResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    movieList.clear();
                    movieList.addAll(response.body().getResults());
                    markFavorites();
                    movieAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MovieSearchActivity.this, "No results found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MovieResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MovieSearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Load popular movies */
    private void loadPopularMovies() {
        progressBar.setVisibility(View.VISIBLE);

        APIInterface apiInterface = APIClient.getMovieClient().create(APIInterface.class);
        Call<MovieResponse> call = apiInterface.getPopularMovies();

        call.enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(@NonNull Call<MovieResponse> call, @NonNull Response<MovieResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    movieList.clear();
                    movieList.addAll(response.body().getResults());
                    markFavorites();
                    movieAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MovieSearchActivity.this, "No popular movies found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MovieResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MovieSearchActivity.this, "Error loading popular movies", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Mark movies as favorite if they exist in Firebase */
    private void markFavorites() {
        for (Movie movie : movieList) {
            for (Movie fav : favoriteMovies) {
                if (movie.getId() == fav.getId()) {
                    movie.setFavorite(true);
                    break;
                }
            }
        }
    }
}
