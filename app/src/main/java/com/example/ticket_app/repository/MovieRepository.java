package com.example.ticket_app.repository;

import androidx.lifecycle.MutableLiveData;

import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.Movie;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MovieRepository {
    private static MovieRepository instance;

    public static MovieRepository getInstance() {
        if (instance == null) instance = new MovieRepository();
        return instance;
    }

    public void getMovies(MutableLiveData<List<Movie>> moviesLiveData, MutableLiveData<Boolean> isLoading) {
        isLoading.setValue(true);
        FirebaseHelper.getFirestore().collection("movies")
                .get()
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        List<Movie> movies = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Movie movie = document.toObject(Movie.class);
                            movie.setId(document.getId());
                            movies.add(movie);
                        }
                        moviesLiveData.setValue(movies);
                    } else {
                        moviesLiveData.setValue(null);
                    }
                });
    }
}
