package com.example.ticket_app.utils;

import android.util.Log;

import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.Movie;
import com.example.ticket_app.models.Showtime;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class DataSeeder {

    public static void seedDataIfNeeded() {
        FirebaseFirestore db = FirebaseHelper.getFirestore();

        // Check if movies already exist
        db.collection("movies").limit(1).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().isEmpty()) {
                Log.d("DataSeeder", "No movies found, seeding data...");
                seedMovies(db);
            } else {
                Log.d("DataSeeder", "Data already exists or fetch failed.");
            }
        });
    }

    private static void seedMovies(FirebaseFirestore db) {
        List<Movie> movies = new ArrayList<>();
        movies.add(new Movie("m1", "Avengers: Endgame", "The grave course of events set in motion by Thanos that wiped out half the universe and fractured the Avengers ranks forces the remaining Avengers to take one final stand.", "https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_.jpg", "181 mins"));
        movies.add(new Movie("m2", "Inception", "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.", "https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_.jpg", "148 mins"));
        movies.add(new Movie("m3", "Spider-Man: No Way Home", "With Spider-Man's identity now revealed, Peter asks Doctor Strange for help. When a spell goes wrong, dangerous foes from other worlds start to appear.", "https://m.media-amazon.com/images/M/MV5BZWMyYzFjYTYtNTRjYi00OGExLWEwZGMyZHk4N2E5NWQ2ZTUyXkEyXkFqcGdeQXVyMTEyMjM2NDc2._V1_.jpg", "148 mins"));

        for (Movie movie : movies) {
            db.collection("movies").document(movie.getId()).set(movie)
                    .addOnSuccessListener(aVoid -> {
                        seedShowtimesForMovie(db, movie.getId());
                    });
        }
    }

    private static void seedShowtimesForMovie(FirebaseFirestore db, String movieId) {
        String[] times = {"10:00 AM", "1:30 PM", "4:45 PM", "8:15 PM"};
        for (int i = 0; i < times.length; i++) {
            String showtimeId = movieId + "_st" + i;
            Showtime st = new Showtime(showtimeId, movieId, "theater_01", "2024-12-25 " + times[i]);
            db.collection("showtimes").document(showtimeId).set(st);
        }
    }
}
