
package com.example.skillswap.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView tvWelcome;

    Button btnExploreSkills, btnMySkills, btnRequests,
            btnProfile, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Status bar overlap fix
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        getWindow().setStatusBarColor(
                Color.parseColor("#F8F6FF")
        );

        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(
                        getWindow(),
                        getWindow().getDecorView()
                );

        controller.setAppearanceLightStatusBars(true);

        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvWelcome = findViewById(R.id.tvWelcome);

        btnExploreSkills = findViewById(R.id.btnExploreSkills);
        btnMySkills = findViewById(R.id.btnMySkills);
        btnRequests = findViewById(R.id.btnRequests);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {

            String name = user.getDisplayName();

            if (name == null || name.trim().isEmpty()) {
                name = user.getEmail();
            }

            tvWelcome.setText("Welcome, " + name + "!");

            // Save FCM device token
            saveFCMToken(user);
        }

        // Logout
        btnLogout.setOnClickListener(v -> {

            mAuth.signOut();

            Intent intent = new Intent(
                    DashboardActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Explore Skills
        btnExploreSkills.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ExploreSkillsActivity.class
            ));
        });

        // My Skills
        btnMySkills.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    MySkillsActivity.class
            ));
        });

        // Exchange Requests
        btnRequests.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ExchangeRequestsActivity.class
            ));
        });

        // Profile
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ProfileActivity.class
            ));
        });
    }

    private void saveFCMToken(FirebaseUser user) {

        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {

                    Map<String, Object> tokenData = new HashMap<>();

                    tokenData.put("fcmToken", token);

                    db.collection("users")
                            .document(user.getUid())
                            .set(tokenData, SetOptions.merge())
                            .addOnSuccessListener(unused -> {

                                // Token saved successfully
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        this,
                                        "Token save failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "FCM token error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
