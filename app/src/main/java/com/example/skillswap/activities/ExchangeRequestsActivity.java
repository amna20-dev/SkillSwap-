
package com.example.skillswap.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skillswap.R;
import com.example.skillswap.adapters.RequestAdapter;
import com.example.skillswap.models.ExchangeRequest;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ExchangeRequestsActivity extends AppCompatActivity {

    private RecyclerView recyclerIncomingRequests;
    private RecyclerView recyclerSentRequests;

    private TextView tvIncomingEmpty;
    private TextView tvSentEmpty;

    private Button btnRequestsBack;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private ListenerRegistration incomingListener;
    private ListenerRegistration sentListener;

    private RequestAdapter incomingAdapter;
    private RequestAdapter sentAdapter;

    private final List<ExchangeRequest> incomingList = new ArrayList<>();
    private final List<ExchangeRequest> sentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exchange_requests);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Connect XML views
        recyclerIncomingRequests =
                findViewById(R.id.recyclerIncomingRequests);

        recyclerSentRequests =
                findViewById(R.id.recyclerSentRequests);

        tvIncomingEmpty =
                findViewById(R.id.tvIncomingEmpty);

        tvSentEmpty =
                findViewById(R.id.tvSentEmpty);

        btnRequestsBack =
                findViewById(R.id.btnRequestsBack);

        // RecyclerView layouts
        recyclerIncomingRequests.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerSentRequests.setLayoutManager(
                new LinearLayoutManager(this));

        recyclerIncomingRequests.setNestedScrollingEnabled(false);
        recyclerSentRequests.setNestedScrollingEnabled(false);

        // Incoming requests adapter
        incomingAdapter = new RequestAdapter(
                incomingList,
                true,
                new RequestAdapter.OnRequestActionListener() {

                    @Override
                    public void onAccept(ExchangeRequest request) {
                        updateRequestStatus(
                                request.getRequestId(),
                                "Accepted"
                        );
                    }

                    @Override
                    public void onReject(ExchangeRequest request) {
                        updateRequestStatus(
                                request.getRequestId(),
                                "Rejected"
                        );
                    }
                }
        );

        // Sent requests adapter
        sentAdapter = new RequestAdapter(
                sentList,
                false,
                null
        );

        recyclerIncomingRequests.setAdapter(incomingAdapter);
        recyclerSentRequests.setAdapter(sentAdapter);

        // Back button
        btnRequestsBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadRequests();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (incomingListener != null) {
            incomingListener.remove();
            incomingListener = null;
        }

        if (sentListener != null) {
            sentListener.remove();
            sentListener = null;
        }
    }

    private void loadRequests() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(
                    this,
                    "Please login again",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        String userId = user.getUid();

        // Load incoming requests
        incomingListener = db.collection("requests")
                .whereEqualTo("receiverId", userId)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Incoming error: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (value == null) return;

                    incomingList.clear();

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        incomingList.add(convertRequest(doc));
                    }

                    incomingAdapter.updateRequests(incomingList);

                    tvIncomingEmpty.setVisibility(
                            incomingList.isEmpty()
                                    ? View.VISIBLE
                                    : View.GONE
                    );
                });

        // Load sent requests
        sentListener = db.collection("requests")
                .whereEqualTo("senderId", userId)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Sent error: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (value == null) return;

                    sentList.clear();

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        sentList.add(convertRequest(doc));
                    }

                    sentAdapter.updateRequests(sentList);

                    tvSentEmpty.setVisibility(
                            sentList.isEmpty()
                                    ? View.VISIBLE
                                    : View.GONE
                    );
                });
    }

    // Convert Firestore document into ExchangeRequest model
    private ExchangeRequest convertRequest(DocumentSnapshot doc) {

        String requestId = doc.getId();

        String senderId = doc.getString("senderId");
        String senderName = doc.getString("senderName");

        String receiverId = doc.getString("receiverId");
        String receiverName = doc.getString("receiverName");

        String skillName = doc.getString("skillName");
        String offeredSkill = doc.getString("offeredSkill");

        String message = doc.getString("message");
        String status = doc.getString("status");

        Timestamp createdAt = doc.getTimestamp("createdAt");

        return new ExchangeRequest(
                requestId,
                senderId,
                senderName,
                receiverId,
                receiverName,
                skillName,
                offeredSkill,
                message,
                status,
                createdAt
        );
    }

    // Accept or reject incoming request
    private void updateRequestStatus(
            String requestId,
            String newStatus
    ) {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) return;

        db.collection("requests")
                .document(requestId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(
                                this,
                                "Request not found",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    String receiverId =
                            document.getString("receiverId");

                    String currentStatus =
                            document.getString("status");

                    // Only receiver can update request
                    if (!user.getUid().equals(receiverId)) {
                        Toast.makeText(
                                this,
                                "You cannot update this request",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    // Only pending requests can be processed
                    if (!"Pending".equalsIgnoreCase(currentStatus)) {
                        Toast.makeText(
                                this,
                                "This request has already been processed",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    db.collection("requests")
                            .document(requestId)
                            .update("status", newStatus)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        "Request " + newStatus + "!",
                                        Toast.LENGTH_LONG
                                ).show();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Error: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }
}
