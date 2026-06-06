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
import com.scu.moviebookexplorer.R;
import com.scu.moviebookexplorer.models.Book;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private Context context;
    private List<Book> bookList;
    private OnFavoriteClickListener favoriteClickListener;

    // Listener interface
    public interface OnFavoriteClickListener {
        void onFavoriteClick(Book book, boolean isFavorite);
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteClickListener = listener;
    }

    public BookAdapter(Context context, List<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);

        holder.title.setText(book.getTitle());
        holder.author.setText(book.getAuthor());

        String coverUrl = book.getCoverUrl();
        if (coverUrl != null && !coverUrl.isEmpty()) {
            if (coverUrl.startsWith("http://")) coverUrl = coverUrl.replace("http://", "https://");
            Glide.with(context).load(coverUrl).placeholder(R.drawable.ic_baseline_image_24).into(holder.cover);
        } else {
            holder.cover.setImageResource(R.drawable.ic_baseline_image_24);
        }

        // Set favorite icon
        holder.buttonFavorite.setImageResource(book.isFavorite()
                ? R.drawable.ic_baseline_favorite_24
                : R.drawable.ic_baseline_favorite_border_24);

        // add/remove favourite books
        holder.buttonFavorite.setOnClickListener(v -> {
            boolean newFavorite = !book.isFavorite();
            book.setFavorite(newFavorite);
            holder.buttonFavorite.setImageResource(newFavorite
                    ? R.drawable.ic_baseline_favorite_24
                    : R.drawable.ic_baseline_favorite_border_24);

            Toast.makeText(context, newFavorite ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();

            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(book, newFavorite);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView title, author;
        ImageView cover;
        ImageButton buttonFavorite;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.bookTitle);
            author = itemView.findViewById(R.id.bookAuthor);
            cover = itemView.findViewById(R.id.bookCover);
            buttonFavorite = itemView.findViewById(R.id.buttonFavorite);
        }
    }
}
