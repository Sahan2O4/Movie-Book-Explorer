package com.scu.moviebookexplorer.utils;

import com.scu.moviebookexplorer.models.BookResponse;
import com.scu.moviebookexplorer.models.MovieResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface APIInterface {

    // ==================== Movies API ====================
    // Get popular movies
    @GET("movie/popular?api_key=3853f051245c84152d77a743378bee24&language=en-US&page=1")
    Call<MovieResponse> getPopularMovies();

    // Search movies by query
    @GET("search/movie?api_key=3853f051245c84152d77a743378bee24&language=en-US&page=1")
    Call<MovieResponse> searchMovies(@Query("query") String query);

    // ==================== Books API ====================
    // Search books by query
    @GET("volumes")
    Call<BookResponse> searchBooks(@Query("q") String query);
}
