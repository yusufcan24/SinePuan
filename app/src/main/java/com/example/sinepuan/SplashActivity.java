package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

import android.content.Intent;
import android.content.SharedPreferences; // 🌟 Oturum kontrolü için eklendi
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 3000; // 3 Saniye (3000 milisaniye)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // 🌟 OTOMATİK GİRİŞ KONTROLÜ
                // Hafızaya (SharedPreferences) bakıyoruz: Daha önce biri giriş yapmış mı?
                SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);
                String loggedInUser = prefs.getString("loggedInUser", null);

                Intent i;

                if (loggedInUser != null) {
                    // Eğer kullanıcı daha önce giriş yaptıysa, direkt Film Listesi sayfasına gönder!
                    i = new Intent(SplashActivity.this, MovieListActivity.class);
                } else {
                    // Eğer ilk defa açıyorsa veya çıkış yapmışsa Login sayfasına gönder!
                    i = new Intent(SplashActivity.this, LoginActivity.class);
                }

                startActivity(i);

                // Geri tuşuna basınca tekrar splash ekranına (logoya) dönmemek için bu sayfayı kapatıyoruz
                finish();
            }
        }, SPLASH_TIME_OUT);
    }
}