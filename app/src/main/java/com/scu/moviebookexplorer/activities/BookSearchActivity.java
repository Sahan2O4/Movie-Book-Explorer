package com.scu.moviebookexplorer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.adapters.BookAdapter;
import com.scu.moviebookexplorer.models.Book;
import com.scu.moviebookexplorer.models.BookResponse;
import com.scu.moviebookexplorer.utils.APIClient;
import com.scu.moviebookexplorer.utils.APIInterface;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookSearchActivity extends AppCompatActivity {

    private EditText searchInput;
    private ImageButton searchButton;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private Button buttonViewFavorites;

    private BookAdapter bookAdapter;
    private List<Book> bookList;
    private Set<String> favoriteBookIds; // track favorited book IDs

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_search);

        searchInput = findViewById(R.id.searchInput);
        searchButton = findViewById(R.id.searchButton);
        recyclerView = findViewById(R.id.recyclerViewBooks);
        progressBar = findViewById(R.id.progressBar);
        buttonViewFavorites = findViewById(R.id.buttonViewFavoritesBooks);

        bookList = new ArrayList<>();
        favoriteBookIds = new HashSet<>();
        bookAdapter = new BookAdapter(this, bookList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(bookAdapter);

        db = FirebaseFirestore.getInstance();

        loadFavoritesFromFirebase();

        // Search functionality
        searchButton.setOnClickListener(v -> {
            String query = searchInput.getText().toString().trim();
            if (!TextUtils.isEmpty(query)) {
                fetchBooks(query);
            } else {
                Toast.makeText(this, "Enter a search term", Toast.LENGTH_SHORT).show();
            }
        });

        // View favorites button
        buttonViewFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(BookSearchActivity.this, FavoriteBooksActivity.class);
            startActivity(intent);
        });
    }

    // Load favorited book IDs from Firestore
    private void loadFavoritesFromFirebase() {
        db.collection("favorites")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        favoriteBookIds.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            favoriteBookIds.add(doc.getId());
                        }
                        // update adapter to reflect favorites if books are already loaded
                        for (Book book : bookList) {
                            if (favoriteBookIds.contains(book.getId())) {
                                book.setFavorite(true);
                            }
                        }
                        bookAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void fetchBooks(String query) {
        progressBar.setVisibility(ProgressBar.VISIBLE);

        APIInterface apiInterface = APIClient.getBooksClient().create(APIInterface.class);
        Call<BookResponse> call = apiInterface.searchBooks(query);

        call.enqueue(new Callback<BookResponse>() {
            @Override
            public void onResponse(@NonNull Call<BookResponse> call, @NonNull Response<BookResponse> response) {
                progressBar.setVisibility(ProgressBar.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getItems() != null) {
                    bookList.clear();

                    for (BookResponse.BookItem item : response.body().getItems()) {
                        Book book = new Book(
                                item.getId(),
                                item.getVolumeInfo().getTitle(),
                                item.getVolumeInfo().getAuthors() != null
                                        ? String.join(", ", item.getVolumeInfo().getAuthors())
                                        : "Unknown",
                                item.getVolumeInfo().getImageLinks() != null
                                        ? item.getVolumeInfo().getImageLinks().getThumbnail()
                                        : ""
                        );

                        // Check if this book is already favorited
                        if (favoriteBookIds.contains(book.getId())) {
                            book.setFavorite(true);
                        }

                        bookList.add(book);
                    }

                    bookAdapter.notifyDataSetChanged();

                    // Add click listener for favorite button inside adapter
                    bookAdapter.setOnFavoriteClickListener((book, isFavorite) -> {
                        if (isFavorite) {
                            addBookToFirebase(book);
                        } else {
                            removeBookFromFirebase(book);
                        }
                    });

                } else {
                    Toast.makeText(BookSearchActivity.this, "No results found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<BookResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(BookSearchActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addBookToFirebase(Book book) {
        db.collection("favorites")
                .document(book.getId())
                .set(book)
                .addOnSuccessListener(aVoid -> favoriteBookIds.add(book.getId()))
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to add favorite", Toast.LENGTH_SHORT).show());
    }

    private void removeBookFromFirebase(Book book) {
        db.collection("favorites")
                .document(book.getId())
                .delete()
                .addOnSuccessListener(aVoid -> favoriteBookIds.remove(book.getId()))
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to remove favorite", Toast.LENGTH_SHORT).show());
    }
}
