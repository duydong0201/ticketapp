package com.example.ticket_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ticket_app.R;
import com.example.ticket_app.adapters.MovieAdapter;
import com.example.ticket_app.databinding.ActivityMainBinding;
import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.Movie;
import com.example.ticket_app.viewmodels.AuthViewModel;
import com.example.ticket_app.viewmodels.MovieViewModel;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private ActivityMainBinding binding;
    private MovieViewModel movieViewModel;
    private AuthViewModel authViewModel;
    private MovieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Auto Login Check
        if (FirebaseHelper.getAuth().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Seed data for the first time
        com.example.ticket_app.utils.DataSeeder.seedDataIfNeeded();

        setSupportActionBar(binding.toolbar);

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupRecyclerView();
        observeViewModel();

        movieViewModel.fetchMovies();
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter(new ArrayList<>(), this);
        binding.rvMovies.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMovies.setAdapter(adapter);
    }

    private void observeViewModel() {
        movieViewModel.getMoviesLiveData().observe(this, movies -> {
            if (movies != null) {
                adapter.setMovieList(movies);
            }
        });

        movieViewModel.getIsLoading().observe(this, loading -> {
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(this, BookingActivity.class);
        intent.putExtra("movie", movie);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_history) {
            startActivity(new Intent(this, TicketHistoryActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            authViewModel.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
