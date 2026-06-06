package com.scu.moviebookexplorer.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.adapters.BookAdapter;
import com.scu.moviebookexplorer.models.Book;

import java.util.ArrayList;
import java.util.List;

public class FavoriteBooksActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookAdapter adapter;
    private List<Book> favoriteBooks;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites); // reuse your layout

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        favoriteBooks = new ArrayList<>();
        adapter = new BookAdapter(this, favoriteBooks);
        recyclerView.setAdapter(adapter);

        //Connection to firebase


        db = FirebaseFirestore.getInstance();

        fetchFavoriteBooks();
    }

    private void fetchFavoriteBooks() {
        db.collection("favorites")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        favoriteBooks.clear();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            book.setFavorite(true); // all fetched books are favorites
                            favoriteBooks.add(book);
                        }

                        if (favoriteBooks.isEmpty()) {
                            Toast.makeText(this, "No favorite books yet!", Toast.LENGTH_SHORT).show();
                        }

                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
