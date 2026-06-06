package com.scu.moviebookexplorer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.scu.moviebookexplorer.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Handle notch
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainContainer), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), systemBars.top + 16, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        // Buttons
        Button buttonBooks = findViewById(R.id.buttonBooks);
        Button buttonMovies = findViewById(R.id.buttonMovies);

        // Navigate to BooksActivity
        buttonBooks.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, BookSearchActivity.class);
            startActivity(intent);
        });

        // Navigate to MoviesActivity
        buttonMovies.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MovieSearchActivity.class);

            startActivity(intent);
        });
    }
}
