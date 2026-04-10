package com.example.ticket_app.activities;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ticket_app.adapters.TicketAdapter;
import com.example.ticket_app.databinding.ActivityTicketHistoryBinding;
import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.Ticket;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class TicketHistoryActivity extends AppCompatActivity {

    private ActivityTicketHistoryBinding binding;
    private TicketAdapter adapter;
    private List<Ticket> ticketList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbarHistory);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarHistory.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        fetchTickets();
    }

    private void setupRecyclerView() {
        adapter = new TicketAdapter(ticketList);
        binding.rvTickets.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTickets.setAdapter(adapter);
    }

    private void fetchTickets() {
        binding.progressBar.setVisibility(View.VISIBLE);
        FirebaseHelper.getFirestore().collection("tickets")
                .whereEqualTo("userId", FirebaseHelper.getCurrentUserId())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        ticketList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Ticket ticket = document.toObject(Ticket.class);
                            ticketList.add(ticket);
                        }
                        adapter.setTicketList(ticketList);
                    }
                });
    }
}
