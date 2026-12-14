
package com.example.skillswap.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class ExploreSkillsActivity extends AppCompatActivity {

    EditText etSearchSkill;
    Button btnBackDashboard, btnAddSkill;
    LinearLayout skillsContainer;

    FirebaseFirestore db;
    FirebaseAuth mAuth;
    ListenerRegistration skillsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_skills);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etSearchSkill = findViewById(R.id.etSearchSkill);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
        btnAddSkill = findViewById(R.id.btnAddSkill);
        skillsContainer = findViewById(R.id.skillsContainer);

        // Hide static sample skills from XML
        skillsContainer.removeAllViews();

        btnAddSkill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ExploreSkillsActivity.this,
                    AddSkillActivity.class
            );
            startActivity(intent);
        });

        btnBackDashboard.setOnClickListener(v -> finish());

        etSearchSkill.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterSkills(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadSkills();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (skillsListener != null) {
            skillsListener.remove();
            skillsListener = null;
        }
    }

    private void loadSkills() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String currentUserId = currentUser.getUid();

        skillsListener = db.collection("skills")
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error loading skills: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value == null) return;

                    skillsContainer.removeAllViews();

                    boolean hasOtherSkills = false;

                    for (DocumentSnapshot document : value.getDocuments()) {

                        String skillName = document.getString("skillName");
                        String category = document.getString("category");
                        String description = document.getString("description");
                        String userName = document.getString("userName");
                        String ownerId = document.getString("userId");

                        // Skip incomplete skill records
                        if (skillName == null ||
                                ownerId == null ||
                                ownerId.isEmpty()) {
                            continue;
                        }

                        // Hide current student's own skills
                        if (ownerId.equals(currentUserId)) {
                            continue;
                        }

                        hasOtherSkills = true;

                        TextView skillCard = new TextView(this);

                        skillCard.setText(
                                skillName +
                                        "\nCategory: " +
                                        (category != null ? category : "Other") +
                                        "\nOffered by: " +
                                        (userName != null ? userName : "Student") +
                                        "\n" +
                                        (description != null ? description : "") +
                                        "\n\nTap to send exchange request"
                        );

                        skillCard.setTextSize(15);
                        skillCard.setTextColor(
                                Color.parseColor("#29213D")
                        );
                        skillCard.setPadding(45, 35, 35, 35);
                        skillCard.setBackgroundColor(
                                Color.parseColor("#E9E1F8")
                        );

                        skillCard.setTag("firebase_skill");

                        // Open request form
                        skillCard.setOnClickListener(v -> {

                            Intent intent = new Intent(
                                    ExploreSkillsActivity.this,
                                    SendExchangeRequestActivity.class
                            );

                            intent.putExtra("receiverId", ownerId);
                            intent.putExtra("receiverName",
                                    userName != null ? userName : "Student");
                            intent.putExtra("requestedSkill", skillName);

                            startActivity(intent);
                        });

                        LinearLayout.LayoutParams params =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        params.setMargins(0, 0, 0, 25);

                        skillsContainer.addView(skillCard, params);
                    }

                    if (!hasOtherSkills) {

                        TextView emptyMessage = new TextView(this);

                        emptyMessage.setText(
                                "No skills are available from other students yet."
                        );

                        emptyMessage.setTextSize(15);
                        emptyMessage.setTextColor(
                                Color.parseColor("#77718A")
                        );
                        emptyMessage.setPadding(20, 30, 20, 30);

                        skillsContainer.addView(emptyMessage);
                    }

                    filterSkills(etSearchSkill.getText().toString());
                });
    }

    private void filterSkills(String query) {

        String search = query.toLowerCase().trim();

        for (int i = 0; i < skillsContainer.getChildCount(); i++) {

            View child = skillsContainer.getChildAt(i);

            if (child instanceof TextView) {

                TextView skill = (TextView) child;

                String skillText = skill.getText()
                        .toString().toLowerCase();

                skill.setVisibility(
                        skillText.contains(search)
                                ? View.VISIBLE
                                : View.GONE
                );
            }
        }
    }
}
