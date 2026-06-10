package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Firebase Kütüphaneleri
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText editTextSearch;
    Button buttonSearch;
    ListView listViewResults;
    WebView webViewNews;
    ArrayList<String> ratingResults;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Firestore'u Başlat
        db = FirebaseFirestore.getInstance();

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonSearch = findViewById(R.id.buttonSearch);
        listViewResults = findViewById(R.id.listViewResults);
        webViewNews = findViewById(R.id.webViewNews);

        ratingResults = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ratingResults);
        listViewResults.setAdapter(adapter);

        // WebView Haberler Kısmı
        if (webViewNews != null) {
            WebSettings webSettings = webViewNews.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webViewNews.setWebViewClient(new WebViewClient());
            webViewNews.loadUrl("https://www.beyazperde.com/haberler/");
        }

        // --- ARAMA BUTONU İŞLEMLERİ ---
        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String keyword = editTextSearch.getText().toString().trim();
                ratingResults.clear();

                if (keyword.isEmpty()) {
                    // İŞTE YARIM KALAN SATIR BURASIYDI :)
                    Toast.makeText(SearchActivity.this, "Lütfen bir film ismi girin!", Toast.LENGTH_SHORT).show();
                    adapter.notifyDataSetChanged();
                    return;
                }


                // FİREBASE'DE FİLM ARAMA SORGUSU
                db.collection("Ratings")
                        .whereGreaterThanOrEqualTo("movieName", keyword)
                        .whereLessThanOrEqualTo("movieName", keyword + "\uf8ff")
                        .get()
                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                                if (queryDocumentSnapshots.isEmpty()) {
                                    Toast.makeText(SearchActivity.this, "Bu film için henüz puan verilmemiş!", Toast.LENGTH_SHORT).show();
                                } else {
                                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {

                                        String username = document.getString("username");
                                        Double ratingDouble = document.getDouble("rating");
                                        String comment = document.getString("comment");

                                        float rating = (ratingDouble != null) ? ratingDouble.floatValue() : 0.0f;
                                        if (username == null) username = "Bilinmeyen Kullanıcı";

                                        if (comment == null || comment.trim().isEmpty()) {
                                            comment = "Yorum yapılmamış.";
                                        }

                                        ratingResults.add(username + " -> " + rating + " ⭐\n💬 Yorum: " + comment);
                                    }
                                }
                                adapter.notifyDataSetChanged();
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(SearchActivity.this, "Arama sırasında bir hata oluştu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }
}