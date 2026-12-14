
package com.example.skillswap.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class AddSkillActivity extends AppCompatActivity {

    EditText etSkillName, etSkillDescription;
    Spinner spSkillCategory;
    Button btnSaveSkill, btnCancelSkill;

    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_skill);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etSkillName = findViewById(R.id.etSkillName);
        etSkillDescription = findViewById(R.id.etSkillDescription);
        spSkillCategory = findViewById(R.id.spSkillCategory);

        btnSaveSkill = findViewById(R.id.btnSaveSkill);
        btnCancelSkill = findViewById(R.id.btnCancelSkill);

        String[] categories = {
                "Select Category",
                "Technology",
                "Design",
                "Business",
                "Communication",
                "Creative Arts",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSkillCategory.setAdapter(adapter);

        btnSaveSkill.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Save button clicked!",
                    Toast.LENGTH_SHORT).show();

            saveSkill();
        });

        btnCancelSkill.setOnClickListener(v -> finish());
    }

    private void saveSkill() {

        String skillName = etSkillName.getText()
                .toString().trim();

        String description = etSkillDescription.getText()
                .toString().trim();

        String category = spSkillCategory.getSelectedItem().toString();

        // Validate skill name
        if (skillName.isEmpty()) {
            etSkillName.setError("Enter skill name");
            return;
        }

        // Validate category
        if (spSkillCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this,
                    "Please select a category",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate description
        if (description.isEmpty()) {
            etSkillDescription.setError("Enter description");
            return;
        }

        // Check logged-in user
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveSkill.setEnabled(false);
        btnSaveSkill.setText("Saving...");

        // Prepare skill data
        Map<String, Object> skill = new HashMap<>();

        skill.put("skillName", skillName);
        skill.put("category", category);
        skill.put("description", description);
        skill.put("userId", user.getUid());

        skill.put("userName",
                user.getDisplayName() != null
                        ? user.getDisplayName()
                        : "Student");

        skill.put("userEmail", user.getEmail());
        skill.put("createdAt", FieldValue.serverTimestamp());

        // Save data in Firebase Firestore
        db.collection("skills")
                .add(skill)

                .addOnSuccessListener(documentReference -> {

                    Log.d("SKILL_SAVE",
                            "Skill saved: " + documentReference.getId());

                    Toast.makeText(AddSkillActivity.this,
                            "Skill saved successfully!",
                            Toast.LENGTH_LONG).show();

                    finish();
                })

                .addOnFailureListener(e -> {

                    btnSaveSkill.setEnabled(true);
                    btnSaveSkill.setText("Save Skill");

                    Log.e("SKILL_SAVE_ERROR",
                            "Firebase error", e);

                    Toast.makeText(AddSkillActivity.this,
                            "Firebase Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
