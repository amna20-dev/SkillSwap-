
package com.example.skillswap.activities;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SendExchangeRequestActivity extends AppCompatActivity {

    EditText etRequestedSkill, etOfferedSkill, etRequestMessage;
    Button btnSendRequest, btnCancelRequest;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String receiverId;
    String receiverName;
    String requestedSkill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_exchange_request);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etRequestedSkill = findViewById(R.id.etRequestedSkill);
        etOfferedSkill = findViewById(R.id.etOfferedSkill);
        etRequestMessage = findViewById(R.id.etRequestMessage);

        btnSendRequest = findViewById(R.id.btnSendRequest);
        btnCancelRequest = findViewById(R.id.btnCancelRequest);

        Intent intent = getIntent();

        receiverId = intent.getStringExtra("receiverId");
        receiverName = intent.getStringExtra("receiverName");
        requestedSkill = intent.getStringExtra("requestedSkill");

        if (requestedSkill != null) {
            etRequestedSkill.setText(requestedSkill);
        }

        btnSendRequest.setOnClickListener(v -> sendRequest());

        btnCancelRequest.setOnClickListener(v -> finish());
    }

    private void sendRequest() {

        String requested = etRequestedSkill.getText().toString().trim();
        String offered = etOfferedSkill.getText().toString().trim();
        String message = etRequestMessage.getText().toString().trim();

        if (requested.isEmpty()) {
            etRequestedSkill.setError("Enter requested skill");
            return;
        }

        if (offered.isEmpty()) {
            etOfferedSkill.setError("Enter your offered skill");
            return;
        }

        if (message.isEmpty()) {
            etRequestMessage.setError("Write a short message");
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (receiverId == null || receiverId.isEmpty()) {
            Toast.makeText(this, "Student information is missing.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (receiverId.equals(user.getUid())) {
            Toast.makeText(this, "You cannot send a request to yourself.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        btnSendRequest.setEnabled(false);
        btnSendRequest.setText("Checking...");

        String senderId = user.getUid();

        // Check for an existing pending request
        db.collection("requests")
                .whereEqualTo("senderId", senderId)
                .whereEqualTo("receiverId", receiverId)
                .whereEqualTo("skillName", requested)
                .whereEqualTo("status", "Pending")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (!querySnapshot.isEmpty()) {

                        btnSendRequest.setEnabled(true);
                        btnSendRequest.setText("Send Request");

                        Toast.makeText(this,
                                "You already have a pending request for this skill!",
                                Toast.LENGTH_LONG).show();

                        return;
                    }

                    saveRequest(user, requested, offered, message);
                })
                .addOnFailureListener(e -> {

                    btnSendRequest.setEnabled(true);
                    btnSendRequest.setText("Send Request");

                    Toast.makeText(this,
                            "Error checking requests: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void saveRequest(
            FirebaseUser user,
            String requested,
            String offered,
            String message
    ) {

        String senderName = user.getDisplayName();

        if (senderName == null || senderName.trim().isEmpty()) {
            senderName = "Student";
        }

        btnSendRequest.setText("Sending...");

        Map<String, Object> request = new HashMap<>();

        request.put("senderId", user.getUid());
        request.put("senderName", senderName);
        request.put("receiverId", receiverId);
        request.put("receiverName",
                receiverName != null ? receiverName : "Student");

        request.put("skillName", requested);
        request.put("offeredSkill", offered);
        request.put("message", message);
        request.put("status", "Pending");
        request.put("createdAt", FieldValue.serverTimestamp());

        db.collection("requests")
                .add(request)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,
                            "Exchange request sent successfully!",
                            Toast.LENGTH_LONG).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    btnSendRequest.setEnabled(true);
                    btnSendRequest.setText("Send Request");

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
