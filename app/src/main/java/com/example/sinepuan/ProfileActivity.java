package com.example.sinepuan;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    TextView textProfileName;
    ListView listViewFavorites, listViewWatchlist;
    Button buttonProfileGoBack, buttonLogout;

    FirebaseFirestore db;
    String currentUser;

    // Ekranda görünen listeler (Emojili)
    ArrayList<String> favoritesList;
    ArrayList<String> watchlistList;

    // Veritabanı işlemleri için saf film isimleri (Emojisiz)
    ArrayList<String> favoritesRawNames;
    ArrayList<String> watchlistRawNames;

    ArrayAdapter<String> favoritesAdapter;
    ArrayAdapter<String> watchlistAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();

        textProfileName = findViewById(R.id.textProfileName);
        listViewFavorites = findViewById(R.id.listViewFavorites);
        listViewWatchlist = findViewById(R.id.listViewWatchlist);
        buttonProfileGoBack = findViewById(R.id.buttonProfileGoBack);
        buttonLogout = findViewById(R.id.buttonLogout);

        // Kullanıcıyı al
        SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);
        currentUser = prefs.getString("loggedInUser", "Kullanıcı");

        textProfileName.setText("Hoş Geldin, " + currentUser);

        // Listeleri ve Adaptörleri hazırla
        favoritesList = new ArrayList<>();
        watchlistList = new ArrayList<>();
        favoritesRawNames = new ArrayList<>();
        watchlistRawNames = new ArrayList<>();

        favoritesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, favoritesList);
        watchlistAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, watchlistList);

        listViewFavorites.setAdapter(favoritesAdapter);
        listViewWatchlist.setAdapter(watchlistAdapter);

        // Verileri Firebase'den Çek
        loadUserData();

        // 🌟 Geri Dön Butonu
        buttonProfileGoBack.setOnClickListener(v -> finish());

        // 🌟 Çıkış Yap Butonu
        buttonLogout.setOnClickListener(v -> {
            // Oturumu temizle
            prefs.edit().remove("loggedInUser").apply();

            // Login sayfasına yönlendir ve arkadaki tüm sayfaları kapat
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // 🌟 Favorilerden Silme İşlemi (Uzun Basınca)
        listViewFavorites.setOnItemLongClickListener((parent, view, position, id) -> {
            if (favoritesRawNames.isEmpty()) return false; // Eğer liste boş yazısı varsa işlem yapma

            String movieToDelete = favoritesRawNames.get(position);
            showDeleteDialog("Favorites", movieToDelete);
            return true;
        });

        // 🌟 İzleme Listesinden Silme İşlemi (Uzun Basınca)
        listViewWatchlist.setOnItemLongClickListener((parent, view, position, id) -> {
            if (watchlistRawNames.isEmpty()) return false;

            String movieToDelete = watchlistRawNames.get(position);
            showDeleteDialog("Watchlist", movieToDelete);
            return true;
        });
    }

    private void loadUserData() {
        // 1. Favorileri Çek
        db.collection("Favorites")
                .whereEqualTo("username", currentUser)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    favoritesList.clear();
                    favoritesRawNames.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String movie = doc.getString("movieName");
                        if (movie != null) {
                            favoritesList.add("❤️ " + movie);
                            favoritesRawNames.add(movie);
                        }
                    }
                    if(favoritesList.isEmpty()) {
                        favoritesList.add("Henüz favori filminiz yok.");
                    }
                    favoritesAdapter.notifyDataSetChanged();
                });

        // 2. İzleme Listesini Çek
        db.collection("Watchlist")
                .whereEqualTo("username", currentUser)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    watchlistList.clear();
                    watchlistRawNames.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String movie = doc.getString("movieName");
                        if (movie != null) {
                            watchlistList.add("📋 " + movie);
                            watchlistRawNames.add(movie);
                        }
                    }
                    if(watchlistList.isEmpty()) {
                        watchlistList.add("İzleme listeniz boş.");
                    }
                    watchlistAdapter.notifyDataSetChanged();
                });
    }

    // Ortak Silme Diyaloğu ve İşlemi
    private void showDeleteDialog(String collectionName, String movieName) {
        new AlertDialog.Builder(this)
                .setTitle("Listeden Çıkar")
                .setMessage(movieName + " filmini listeden çıkarmak istiyor musunuz?")
                .setPositiveButton("Evet, Çıkar", (dialog, which) -> {

                    // Sileceğimiz belgenin ID'sini oluşturuyoruz (Eklerkenki ile aynı)
                    String documentId = currentUser + "_" + movieName;

                    db.collection(collectionName)
                            .document(documentId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(ProfileActivity.this, "Film başarıyla silindi!", Toast.LENGTH_SHORT).show();
                                loadUserData(); // Listeyi anında yenile
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(ProfileActivity.this, "Hata: Silinemedi!", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("İptal", null)
                .show();
    }
}