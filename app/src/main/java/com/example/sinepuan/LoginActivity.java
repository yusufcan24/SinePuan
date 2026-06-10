package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

import android.content.Intent;
import android.content.SharedPreferences; // 🌟 YENİ EKLENDİ
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Firebase Kütüphaneleri
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class LoginActivity extends AppCompatActivity {

    // 1. DatabaseHelper yerine FirebaseFirestore
    FirebaseFirestore db;

    EditText editUsername, editPassword;
    Button btnLogin;
    TextView textGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 2. Firestore'u başlat
        db = FirebaseFirestore.getInstance();

        editUsername = findViewById(R.id.loginUsername);
        editPassword = findViewById(R.id.loginPassword);
        btnLogin = findViewById(R.id.buttonLogin);
        textGoToRegister = findViewById(R.id.textGoToRegister);

        // --- Giriş Yap Butonu Tıklanma Olayı ---
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // .trim() ile yanlışlıkla bırakılan boşlukları temizliyoruz
                String user = editUsername.getText().toString().trim();
                String pass = editPassword.getText().toString().trim();

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Boş alan bırakmayın!", Toast.LENGTH_SHORT).show();
                } else {

                    // 🌟 FİREBASE SORGUSU: Kullanıcı adı ve şifre eşleşiyor mu?
                    db.collection("Users")
                            .whereEqualTo("username", user)
                            .whereEqualTo("password", pass)
                            .get()
                            .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                @Override
                                public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                    // Sonuç boş DEĞİLSE eşleşme başarılıdır
                                    if (!queryDocumentSnapshots.isEmpty()) {
                                        Toast.makeText(LoginActivity.this, "Giriş Başarılı! Hoş Geldiniz.", Toast.LENGTH_SHORT).show();

                                        // 🌟 YENİ: GİRİŞ YAPAN KULLANICIYI HAFIZAYA KAYDETME (Oturum Açma)
                                        SharedPreferences prefs = getSharedPreferences("SinePuanPrefs", MODE_PRIVATE);
                                        SharedPreferences.Editor editor = prefs.edit();
                                        editor.putString("loggedInUser", user); // Giriş yapanın adını "loggedInUser" anahtarıyla kaydet
                                        editor.apply(); // Kaydı onayla
                                        // 🌟 --------------------------------------------------------

                                        // Doğruysa Film Listesi sayfasına yönlendir
                                        Intent intent = new Intent(LoginActivity.this, MovieListActivity.class);
                                        startActivity(intent);
                                        finish(); // Geri tuşuyla tekrar login ekranına düşmemek için kapatıyoruz
                                    } else {
                                        Toast.makeText(LoginActivity.this, "Hatalı kullanıcı adı veya şifre!", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(LoginActivity.this, "Bağlantı hatası: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }
        });

        // --- Üye olmayanlar için Kayıt Ol sayfasına yönlendirme ---
        textGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}