package com.example.ticket_app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.ticket_app.databinding.ActivityBookingBinding;
import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.Movie;
import com.example.ticket_app.models.Showtime;
import com.example.ticket_app.models.Ticket;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingActivity extends AppCompatActivity {

    private ActivityBookingBinding binding;
    private Movie movie;
    private List<Showtime> showtimesList = new ArrayList<>();
    private List<String> showtimeStrings = new ArrayList<>();
    private ArrayAdapter<String> spinnerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        movie = (Movie) getIntent().getSerializableExtra("movie");

        if (movie != null) {
            displayMovieDetails();
            fetchShowtimes();
        }

        binding.btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    private void displayMovieDetails() {
        binding.tvMovieTitle.setText(movie.getTitle());
        binding.tvDescription.setText(movie.getDescription());
        Glide.with(this).load(movie.getImageUrl()).into(binding.ivMoviePoster);
    }

    private void fetchShowtimes() {
        binding.progressBar.setVisibility(View.VISIBLE);
        FirebaseHelper.getFirestore().collection("showtimes")
                .whereEqualTo("movieId", movie.getId())
                .get()
                .addOnCompleteListener(task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Showtime st = document.toObject(Showtime.class);
                            showtimesList.add(st);
                            showtimeStrings.add(st.getTime());
                        }
                        setupSpinner();
                    }
                });
    }

    private void setupSpinner() {
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, showtimeStrings);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerShowtimes.setAdapter(spinnerAdapter);
    }

    private void confirmBooking() {
        String seat = binding.etSeatNumber.getText().toString().trim();
        int selectedPos = binding.spinnerShowtimes.getSelectedItemPosition();

        if (seat.isEmpty()) {
            Toast.makeText(this, "Enter a seat number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedPos < 0 || showtimesList.isEmpty()) {
            Toast.makeText(this, "Select a showtime", Toast.LENGTH_SHORT).show();
            return;
        }

        Showtime selectedShowtime = showtimesList.get(selectedPos);
        String ticketId = UUID.randomUUID().toString();
        Ticket ticket = new Ticket(
                ticketId,
                FirebaseHelper.getCurrentUserId(),
                movie.getId(),
                movie.getTitle(),
                selectedShowtime.getId(),
                selectedShowtime.getTime(),
                seat,
                System.currentTimeMillis()
        );

        binding.progressBar.setVisibility(View.VISIBLE);
        FirebaseHelper.getFirestore().collection("tickets").document(ticketId)
                .set(ticket)
                .addOnCompleteListener(task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Booking Successful!", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Booking Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
