package com.example.sinepuan;

import android.content.SharedPreferences; // 🌟 Eklendi
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class MovieDetailActivity extends AppCompatActivity {

    TextView textDetailTitle, textAverageRating;
    ImageView imageDetailPoster;
    RatingBar ratingBarDetail;
    EditText editMovieComment;
    Button buttonSubmitRating, buttonGoBack;
    WebView webViewTrailer;

    FirebaseFirestore db;
    String movieName;
    String currentUser; // 🌟 Dinamik kullanıcı ismi için

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        db = FirebaseFirestore.getInstance();

        // 🌟 Hafızadan giriş yapan kullanıcıyı çek (Eğer Intent ile gelmezse yedek plan)
        SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);
        currentUser = prefs.getString("loggedInUser", "Bilinmeyen Kullanıcı");

        textDetailTitle = findViewById(R.id.textDetailTitle);
        textAverageRating = findViewById(R.id.textAverageRating);
        imageDetailPoster = findViewById(R.id.imageDetailPoster);
        ratingBarDetail = findViewById(R.id.ratingBarDetail);
        editMovieComment = findViewById(R.id.editMovieComment);
        buttonSubmitRating = findViewById(R.id.buttonSubmitRating);
        buttonGoBack = findViewById(R.id.buttonGoBack);
        webViewTrailer = findViewById(R.id.webViewTrailer);

        movieName = getIntent().getStringExtra("MOVIE_NAME");
        int movieImage = getIntent().getIntExtra("MOVIE_IMAGE", 0);

        if (movieName != null) {
            textDetailTitle.setText(movieName);
            imageDetailPoster.setImageResource(movieImage);
            getAverageRating();
            loadYouTubeTrailer();
        }

        buttonSubmitRating.setOnClickListener(v -> saveRatingAndComment());
        buttonGoBack.setOnClickListener(v -> finish());
    }

    private void saveRatingAndComment() {
        float rating = ratingBarDetail.getRating();
        String comment = editMovieComment.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Lütfen puan verin!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("movieName", movieName);
        data.put("username", currentUser); // 🌟 Artık "Kullanıcı" değil, giriş yapan kişi
        data.put("rating", rating);
        data.put("comment", comment);

        // 🌟 GÜNCELLEME MANTIĞI:
        // Kullanıcı ve film ismine özel benzersiz bir ID oluşturuyoruz (Örn: "Murat_Inception")
        // Böylece kullanıcı aynı filme tekrar puan verirse eski verinin üzerine yazar.
        String documentId = currentUser + "_" + movieName;

        db.collection("Ratings")
                .document(documentId) // 🌟 .add yerine .document().set() kullanıyoruz
                .set(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MovieDetailActivity.this, "Puan Güncellendi!", Toast.LENGTH_SHORT).show();
                    getAverageRating(); // 🌟 Ekrandaki ortalamayı anında tazele
                    editMovieComment.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MovieDetailActivity.this, "Hata: Kaydedilemedi!", Toast.LENGTH_SHORT).show();
                });
    }

    private void getAverageRating() {
        db.collection("Ratings")
                .whereEqualTo("movieName", movieName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    float total = 0;
                    int count = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Double r = doc.getDouble("rating");
                        if (r != null) {
                            total += r.floatValue();
                            count++;
                        }
                    }
                    if (count > 0) {
                        float avg = total / count;
                        textAverageRating.setText("Ortalama Puan: " + String.format("%.1f", avg) + " ⭐ (" + count + " oy)");
                    } else {
                        textAverageRating.setText("Ortalama Puan: Henüz puanlanmamış");
                    }
                });
    }

    private void loadYouTubeTrailer() {
        if (webViewTrailer != null) {
            WebSettings webSettings = webViewTrailer.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webViewTrailer.setWebViewClient(new WebViewClient());
            String searchUrl = "https://www.youtube.com/results?search_query=" + movieName + "+fragman";
            webViewTrailer.loadUrl(searchUrl);
        }
    }
}