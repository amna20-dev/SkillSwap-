package com.example.skillswap.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skillswap.R;
import com.example.skillswap.adapters.SkillAdapter;
import com.example.skillswap.models.Skill;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ExploreSkillsActivity extends AppCompatActivity {

    EditText etSearchSkill;
    Button btnBackDashboard, btnAddSkill;
    RecyclerView recyclerSkills;

    FirebaseFirestore db;
    FirebaseAuth mAuth;
    ListenerRegistration skillsListener;

    SkillAdapter skillAdapter;
    List<Skill> skillList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_skills);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etSearchSkill = findViewById(R.id.etSearchSkill);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
        btnAddSkill = findViewById(R.id.btnAddSkill);
        recyclerSkills = findViewById(R.id.recyclerSkills);

        recyclerSkills.setLayoutManager(new LinearLayoutManager(this));

        skillAdapter = new SkillAdapter(skillList, skill -> {
            Intent intent = new Intent(
                    ExploreSkillsActivity.this,
                    SendExchangeRequestActivity.class
            );

            intent.putExtra("receiverId", skill.getUserId());
            intent.putExtra("receiverName",
                    skill.getUserName() != null ? skill.getUserName() : "Student");
            intent.putExtra("requestedSkill", skill.getSkillName());

            startActivity(intent);
        });

        recyclerSkills.setAdapter(skillAdapter);

        btnAddSkill.setOnClickListener(v -> {
            startActivity(new Intent(
                    ExploreSkillsActivity.this,
                    AddSkillActivity.class
            ));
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
                skillAdapter.filterList(s.toString());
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

                    skillList.clear();

                    for (DocumentSnapshot document : value.getDocuments()) {

                        String skillName = document.getString("skillName");
                        String category = document.getString("category");
                        String description = document.getString("description");
                        String userName = document.getString("userName");
                        String userEmail = document.getString("userEmail");
                        String ownerId = document.getString("userId");

                        // Skip incomplete records
                        if (skillName == null || ownerId == null
                                || ownerId.isEmpty()) {
                            continue;
                        }

                        // Do not show current user's own skills
                        if (ownerId.equals(currentUserId)) {
                            continue;
                        }

                        Timestamp createdAt =
                                document.getTimestamp("createdAt");

                        Skill skill = new Skill(
                                skillName,
                                category != null ? category : "Other",
                                description != null ? description : "",
                                ownerId,
                                userName != null ? userName : "Student",
                                userEmail != null ? userEmail : "",
                                createdAt
                        );

                        skillList.add(skill);
                    }

                    skillAdapter.updateSkills(skillList);

                    // Apply current search after loading updated data
                    skillAdapter.filterList(
                            etSearchSkill.getText().toString()
                    );
                });
    }
}
