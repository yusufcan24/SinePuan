package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

public class Movie {
    private String name;
    private int imageResId;


    public Movie() {
    }

    public Movie(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
    }

    public String getName() {
        return name;
    }

    public int getImageResId() {
        return imageResId;
    }
}