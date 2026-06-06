package com.scu.moviebookexplorer.utils;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class APIClient {

    private static Retrofit movieRetrofit = null;
    private static Retrofit booksRetrofit = null;

    private static final String MOVIE_BASE_URL = "https://api.themoviedb.org/3/";
    private static final String BOOKS_BASE_URL = "https://www.googleapis.com/books/v1/";

    //  MovieSearchActivity
    public static Retrofit getMovieClient() {  // renamed for clarity
        if (movieRetrofit == null) {
            movieRetrofit = new Retrofit.Builder()
                    .baseUrl(MOVIE_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return movieRetrofit;
    }

    //  BookSearchActivity
    public static Retrofit getBooksClient() {
        if (booksRetrofit == null) {
            booksRetrofit = new Retrofit.Builder()
                    .baseUrl(BOOKS_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return booksRetrofit;
    }
}
