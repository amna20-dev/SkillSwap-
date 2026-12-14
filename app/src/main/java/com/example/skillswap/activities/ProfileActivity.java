
package com.example.skillswap.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileName, tvFullName, tvProfileEmail;
    EditText etEditName;
    Button btnUpdateProfile, btnProfileBack;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        tvProfileName = findViewById(R.id.tvProfileName);
        tvFullName = findViewById(R.id.tvFullName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        etEditName = findViewById(R.id.etEditName);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnProfileBack = findViewById(R.id.btnProfileBack);

        loadProfile();

        btnUpdateProfile.setOnClickListener(v -> updateProfile());

        btnProfileBack.setOnClickListener(v -> finish());
    }

    private void loadProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {

            String name = user.getDisplayName();
            String email = user.getEmail();

            if (name == null || name.isEmpty()) {
                name = "Student";
            }

            tvProfileName.setText(name);
            tvFullName.setText(name);
            tvProfileEmail.setText(
                    email != null ? email : "Email unavailable"
            );

            etEditName.setText(name);
        }
    }

    private void updateProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String newName = etEditName.getText().toString().trim();

        if (newName.isEmpty()) {
            etEditName.setError("Enter your name");
            return;
        }

        UserProfileChangeRequest profileUpdates =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(newName)
                        .build();

        btnUpdateProfile.setEnabled(false);

        user.updateProfile(profileUpdates)
                .addOnSuccessListener(unused -> {

                    tvProfileName.setText(newName);
                    tvFullName.setText(newName);

                    btnUpdateProfile.setEnabled(true);

                    Toast.makeText(this,
                            "Profile updated successfully!",
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {

                    btnUpdateProfile.setEnabled(true);

                    Toast.makeText(this,
                            "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
