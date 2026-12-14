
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

public class SignupActivity extends AppCompatActivity {

    EditText etFullName, etSignupEmail;
    EditText etSignupPassword, etConfirmPassword;
    Button btnCreateAccount;
    TextView tvAlreadyLogin;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvAlreadyLogin = findViewById(R.id.tvAlreadyLogin);

        btnCreateAccount.setOnClickListener(v -> {

            String name = etFullName.getText().toString().trim();
            String email = etSignupEmail.getText().toString().trim();
            String password = etSignupPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (name.isEmpty()) {
                etFullName.setError("Enter your full name");
                return;
            }

            if (email.isEmpty() ||
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etSignupEmail.setError("Enter a valid email");
                return;
            }

            if (password.length() < 6) {
                etSignupPassword.setError("Password must be at least 6 characters");
                return;
            }

            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                return;
            }

            btnCreateAccount.setEnabled(false);

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {

                        if (task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null) {

                                UserProfileChangeRequest profileUpdates =
                                        new UserProfileChangeRequest.Builder()
                                                .setDisplayName(name)
                                                .build();

                                user.updateProfile(profileUpdates)
                                        .addOnCompleteListener(profileTask -> {

                                            btnCreateAccount.setEnabled(true);

                                            if (profileTask.isSuccessful()) {
                                                Toast.makeText(this,
                                                        "Account created successfully!",
                                                        Toast.LENGTH_LONG).show();
                                                finish();
                                            } else {
                                                Toast.makeText(this,
                                                        "Account created, but profile update failed.",
                                                        Toast.LENGTH_LONG).show();
                                            }
                                        });
                            }

                        } else {

                            btnCreateAccount.setEnabled(true);

                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Account creation failed";

                            Toast.makeText(this,
                                    error,
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        tvAlreadyLogin.setOnClickListener(v -> finish());
    }
}
