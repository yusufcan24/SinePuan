package com.example.sinepuan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MovieListActivity extends AppCompatActivity {

    ListView listViewMovies;
    ArrayList<Movie> movieList;
    MovieAdapter adapter;
    Button buttonGoToSearch, buttonProfile;

    FirebaseFirestore db;
    String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_list);

        db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);
        currentUser = prefs.getString("loggedInUser", "Bilinmeyen Kullanıcı");

        listViewMovies = findViewById(R.id.listViewMovies);
        buttonGoToSearch = findViewById(R.id.buttonGoToSearch);
        buttonProfile = findViewById(R.id.buttonProfile);

        movieList = new ArrayList<>();
        movieList.add(new Movie("Inception", R.drawable.inception));
        movieList.add(new Movie("Interstellar", R.drawable.interstellar));
        movieList.add(new Movie("The Dark Knight", R.drawable.dark_knight));
        movieList.add(new Movie("Fight Club", R.drawable.fight_club));
        movieList.add(new Movie("The Matrix", R.drawable.the_matrix));
        movieList.add(new Movie("Yüzüklerin Efendisi", R.drawable.lotr));

        adapter = new MovieAdapter(this, movieList);
        listViewMovies.setAdapter(adapter);

        registerForContextMenu(listViewMovies);

        // Kısa Tıklama: Detaylara Git
        listViewMovies.setOnItemClickListener((parent, view, position, id) -> {
            Movie clickedMovie = movieList.get(position);
            Intent intent = new Intent(MovieListActivity.this, MovieDetailActivity.class);
            // Intent Anahtarları BÜYÜK HARF
            intent.putExtra("MOVIE_NAME", clickedMovie.getName());
            intent.putExtra("MOVIE_IMAGE", clickedMovie.getImageResId());
            startActivity(intent);
        });

        // Profile Git
        buttonProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        // Aramaya Git
        buttonGoToSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MovieListActivity.this, SearchActivity.class);
            startActivity(intent);
        });
    }

    // Uzun Tıklama Menüsü
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        String selectedMovieName = movieList.get(info.position).getName();

        menu.setHeaderTitle(selectedMovieName + " Seçenekleri");
        menu.add(0, v.getId(), 0, "Favorilere Ekle");
        menu.add(0, v.getId(), 0, "İzleme Listeme Ekle");
    }

    // Menü İşlemleri ve Firebase Kaydı
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        String selectedMovieName = movieList.get(info.position).getName();

        Map<String, Object> listData = new HashMap<>();
        listData.put("username", currentUser);
        listData.put("movieName", selectedMovieName);

        // Çift eklemeyi önlemek için ID oluştur: "KullanıcıAdı_FilmAdı"
        String docId = currentUser + "_" + selectedMovieName;

        if (item.getTitle().equals("Favorilere Ekle")) {
            db.collection("Favorites")
                    .document(docId) // Duplicate olmasını engeller
                    .set(listData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, selectedMovieName + " Favorilere Eklendi! ❤️", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Hata oluştu!", Toast.LENGTH_SHORT).show());
            return true;

        } else if (item.getTitle().equals("İzleme Listeme Ekle")) {
            db.collection("Watchlist")
                    .document(docId) // Duplicate olmasını engeller
                    .set(listData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, selectedMovieName + " İzleme Listesine Eklendi! 📋", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Hata oluştu!", Toast.LENGTH_SHORT).show());
            return true;
        }

        return super.onContextItemSelected(item);
    }
}