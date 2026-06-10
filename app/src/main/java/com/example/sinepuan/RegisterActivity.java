package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// 🌟 Firebase Kütüphaneleri
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText editTextUsername, editTextPassword;
    Button buttonRegister, buttonRegisterGoBack;

    // Veritabanı bağlantımız (DatabaseHelper yerine)
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Firestore'u başlatıyoruz
        db = FirebaseFirestore.getInstance();

        // XML'deki elemanları Java'ya tanıtıyoruz
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        buttonRegisterGoBack = findViewById(R.id.buttonRegisterGoBack);

        // --- 1. KAYIT OL BUTONU İŞLEMLERİ ---
        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // .trim() ile başındaki/sonundaki görünmez boşlukları temizleyelim
                String user = editTextUsername.getText().toString().trim();
                String pass = editTextPassword.getText().toString().trim();
                String type = "Standart Üye"; // Varsayılan üye tipi

                // 1. KONTROL: Alanlar boş mu diye kontrol ediyoruz
                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                } else {

                    // 🌟 2. KONTROL: FİREBASE'DE BU KULLANICI ADI ZATEN VAR MI?
                    db.collection("Users")
                            .whereEqualTo("username", user)
                            .get()
                            .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                @Override
                                public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                    // Eğer sonuç boş DEĞİLSE (yani böyle biri bulunursa)
                                    if (!queryDocumentSnapshots.isEmpty()) {
                                        Toast.makeText(RegisterActivity.this, "Bu kullanıcı adı zaten alınmış! Lütfen başka bir isim deneyin.", Toast.LENGTH_LONG).show();
                                    } else {
                                        // Boşsa ve isim benzersizse Firebase'e kaydediyoruz

                                        // Verileri bir paket (Map) haline getiriyoruz
                                        Map<String, Object> newUser = new HashMap<>();
                                        newUser.put("username", user);
                                        newUser.put("password", pass);
                                        newUser.put("userType", type);

                                        // "Users" koleksiyonuna ekliyoruz
                                        db.collection("Users")
                                                .add(newUser)
                                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                    @Override
                                                    public void onSuccess(DocumentReference documentReference) {
                                                        Toast.makeText(RegisterActivity.this, "Kayıt Başarılı! Giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
                                                        // Kayıt başarılı olunca otomatik olarak giriş sayfasına dönsün
                                                        finish();
                                                    }
                                                })
                                                .addOnFailureListener(new OnFailureListener() {
                                                    @Override
                                                    public void onFailure(@NonNull Exception e) {
                                                        Toast.makeText(RegisterActivity.this, "Kayıt Başarısız! Bir hata oluştu.", Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                    }
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(RegisterActivity.this, "Bağlantı hatası: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }
        });

        // --- 2. GERİ DÖN BUTONU İŞLEMLERİ ---
        buttonRegisterGoBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Sadece mevcut sayfayı kapatır, alttan otomatik olarak Login sayfası çıkar
                finish();
            }
        });
    }
}