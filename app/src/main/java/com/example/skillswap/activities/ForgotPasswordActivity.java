
package com.example.skillswap.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etResetEmail;
    Button btnResetPassword, btnBackLogin;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        btnBackLogin = findViewById(R.id.btnBackLogin);

        btnResetPassword.setOnClickListener(v -> resetPassword());

        btnBackLogin.setOnClickListener(v -> finish());
    }

    private void resetPassword() {

        String email = etResetEmail.getText().toString().trim();

        if (email.isEmpty()) {
            etResetEmail.setError("Enter your email");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etResetEmail.setError("Enter a valid email");
            return;
        }

        btnResetPassword.setEnabled(false);

        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> {

                    btnResetPassword.setEnabled(true);

                    Toast.makeText(this,
                            "Password reset link sent. Check your email.",
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {

                    btnResetPassword.setEnabled(true);

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
