package com.example.sinepuan; // Kendi paket adınla değiştirmeyi unutma!

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;

public class MovieAdapter extends ArrayAdapter<Movie> {

    public MovieAdapter(Context context, List<Movie> movies) {
        super(context, 0, movies);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Eğer satır tasarımı henüz yaratılmamışsa, item_movie.xml'i bağla
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_movie, parent, false);
        }

        // O anki sıradaki filmi al
        Movie currentMovie = getItem(position);

        // Tasarımdaki resim ve yazı kutularını bul
        ImageView imageView = convertView.findViewById(R.id.imageMoviePoster);
        TextView textView = convertView.findViewById(R.id.textMovieName);

        // Film bilgilerini kutulara yerleştir
        if (currentMovie != null) {


            imageView.setImageResource(currentMovie.getImageResId());
            textView.setText(currentMovie.getName());
        }

        return convertView;
    }
}