package com.example.skillswap.activities;

import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class ExchangeRequestsActivity extends AppCompatActivity {

    LinearLayout incomingRequestsContainer, sentRequestsContainer;
    TextView tvIncomingEmpty, tvSentEmpty;
    Button btnRequestsBack;

    FirebaseFirestore db;
    FirebaseAuth mAuth;

    ListenerRegistration incomingListener;
    ListenerRegistration sentListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exchange_requests);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        incomingRequestsContainer =
                findViewById(R.id.incomingRequestsContainer);

        sentRequestsContainer =
                findViewById(R.id.sentRequestsContainer);

        tvIncomingEmpty = findViewById(R.id.tvIncomingEmpty);
        tvSentEmpty = findViewById(R.id.tvSentEmpty);

        btnRequestsBack = findViewById(R.id.btnRequestsBack);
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
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = user.getUid();

        incomingListener = db.collection("requests")
                .whereEqualTo("receiverId", userId)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Incoming error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value == null) return;

                    incomingRequestsContainer.removeAllViews();

                    if (value.isEmpty()) {
                        tvIncomingEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvIncomingEmpty.setVisibility(View.GONE);

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        addRequestCard(
                                incomingRequestsContainer,
                                doc,
                                true
                        );
                    }
                });

        sentListener = db.collection("requests")
                .whereEqualTo("senderId", userId)
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Sent error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value == null) return;

                    sentRequestsContainer.removeAllViews();

                    if (value.isEmpty()) {
                        tvSentEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvSentEmpty.setVisibility(View.GONE);

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        addRequestCard(
                                sentRequestsContainer,
                                doc,
                                false
                        );
                    }
                });
    }

    private void addRequestCard(
            LinearLayout container,
            DocumentSnapshot doc,
            boolean incoming
    ) {

        String skillName = doc.getString("skillName");
        String senderName = doc.getString("senderName");
        String receiverName = doc.getString("receiverName");
        String offeredSkill = doc.getString("offeredSkill");
        String message = doc.getString("message");
        String status = doc.getString("status");

        if (status == null) status = "Pending";

        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setPadding(35, 30, 35, 30);
        cardLayout.setBackgroundColor(Color.parseColor("#E9E1F8"));

        TextView card = new TextView(this);

        card.setText(
                "Skill to Learn: " +
                        (skillName != null ? skillName : "Unknown") +
                        "\n\nFrom: " +
                        (senderName != null ? senderName : "Student") +
                        "\nTo: " +
                        (receiverName != null ? receiverName : "Student") +
                        "\n\nSkill Offered: " +
                        (offeredSkill != null ? offeredSkill : "Not specified") +
                        "\n\nMessage: " +
                        (message != null ? message : "No message") +
                        "\n\nStatus: " + status
        );

        card.setTextSize(15);
        card.setTextColor(Color.parseColor("#29213D"));

        cardLayout.addView(card);

        if (incoming && "Pending".equalsIgnoreCase(status)) {

            LinearLayout buttonsLayout = new LinearLayout(this);
            buttonsLayout.setOrientation(LinearLayout.HORIZONTAL);
            buttonsLayout.setGravity(Gravity.CENTER);
            buttonsLayout.setPadding(0, 20, 0, 0);

            Button btnAccept = new Button(this);
            btnAccept.setText("Accept");
            btnAccept.setAllCaps(false);
            btnAccept.setTextColor(Color.WHITE);
            btnAccept.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#4CAF50")
                    )
            );

            Button btnReject = new Button(this);
            btnReject.setText("Reject");
            btnReject.setAllCaps(false);
            btnReject.setTextColor(Color.WHITE);
            btnReject.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#D9534F")
                    )
            );

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            buttonParams.setMargins(5, 0, 5, 0);

            buttonsLayout.addView(btnAccept, buttonParams);
            buttonsLayout.addView(btnReject, buttonParams);

            cardLayout.addView(buttonsLayout);

            String requestId = doc.getId();

            btnAccept.setOnClickListener(v ->
                    updateRequestStatus(requestId, "Accepted")
            );

            btnReject.setOnClickListener(v ->
                    updateRequestStatus(requestId, "Rejected")
            );
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 20);

        container.addView(cardLayout, params);
    }

    private void updateRequestStatus(String requestId, String newStatus) {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) return;

        db.collection("requests")
                .document(requestId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(this,
                                "Request not found",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String receiverId = document.getString("receiverId");
                    String status = document.getString("status");

                    if (!user.getUid().equals(receiverId)) {
                        Toast.makeText(this,
                                "You cannot update this request",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!"Pending".equalsIgnoreCase(status)) {
                        Toast.makeText(this,
                                "This request has already been processed",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection("requests")
                            .document(requestId)
                            .update("status", newStatus)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Request " + newStatus + "!",
                                        Toast.LENGTH_LONG).show();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Error: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }
}
