package com.example.sinepuan;

import android.content.Intent;
import android.content.SharedPreferences; // 🌟 Oturum kontrolü için eklendi
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 🌟 YENİ: OTOMATİK GİRİŞ KONTROLÜ
        // LoginActivity'de kaydettiğimiz hafıza dosyasına ulaşıyoruz
        SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);

        // Hafızada "loggedInUser" anahtarıyla kayıtlı biri var mı diye bakıyoruz. Yoksa "null" döner.
        String loggedInUser = prefs.getString("loggedInUser", null);

        if (loggedInUser != null) {
            // Eğer daha önce biri giriş yapmışsa, doğrudan Film Listesi sayfasına yönlendir!
            Intent intent = new Intent(MainActivity.this, MovieListActivity.class);
            startActivity(intent);
            finish(); // Geri tuşuna basınca bu boş sayfaya dönmemesi için kapatıyoruz
        } else {
            // Eğer hafızada kimse yoksa (uygulama ilk kez açılıyorsa veya çıkış yapılmışsa), Login ekranına yönlendir!
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}