
package com.example.skillswap.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DashboardActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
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
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();

            Intent intent = new Intent(
                    DashboardActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });

        btnExploreSkills.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ExploreSkillsActivity.class
            ));
        });

        btnMySkills.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    MySkillsActivity.class
            ));
        });

        btnRequests.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ExchangeRequestsActivity.class
            ));
        });

        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(
                    DashboardActivity.this,
                    ProfileActivity.class
            ));
        });
    }
}
