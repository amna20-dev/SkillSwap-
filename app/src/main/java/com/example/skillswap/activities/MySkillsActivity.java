
package com.example.skillswap.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.skillswap.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class MySkillsActivity extends AppCompatActivity {

    LinearLayout mySkillsContainer;
    TextView tvMySkillsEmpty;
    Button btnAddAnotherSkill, btnMySkillsBack;

    FirebaseFirestore db;
    FirebaseAuth mAuth;
    ListenerRegistration skillsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_skills);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        mySkillsContainer = findViewById(R.id.mySkillsContainer);
        tvMySkillsEmpty = findViewById(R.id.tvMySkillsEmpty);
        btnAddAnotherSkill = findViewById(R.id.btnAddAnotherSkill);
        btnMySkillsBack = findViewById(R.id.btnMySkillsBack);

        btnAddAnotherSkill.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MySkillsActivity.this,
                    AddSkillActivity.class
            );
            startActivity(intent);
        });

        btnMySkillsBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadMySkills();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (skillsListener != null) {
            skillsListener.remove();
            skillsListener = null;
        }
    }

    private void loadMySkills() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        skillsListener = db.collection("skills")
                .whereEqualTo("userId", user.getUid())
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value == null) return;

                    mySkillsContainer.removeAllViews();

                    if (value.isEmpty()) {
                        tvMySkillsEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvMySkillsEmpty.setVisibility(View.GONE);

                    for (DocumentSnapshot document : value.getDocuments()) {

                        String name = document.getString("skillName");
                        String category = document.getString("category");
                        String description = document.getString("description");

                        LinearLayout card = new LinearLayout(this);
                        card.setOrientation(LinearLayout.VERTICAL);
                        card.setPadding(30, 30, 30, 30);
                        card.setBackgroundColor(
                                Color.parseColor("#E9E1F8")
                        );

                        TextView skillDetails = new TextView(this);

                        skillDetails.setText(
                                (name != null ? name : "Unnamed Skill") +
                                        "\n\nCategory: " +
                                        (category != null ? category : "Other") +
                                        "\n\nDescription: " +
                                        (description != null ? description : "")
                        );

                        skillDetails.setTextSize(15);
                        skillDetails.setTextColor(
                                Color.parseColor("#29213D")
                        );

                        card.addView(skillDetails);

                        LinearLayout buttonsLayout = new LinearLayout(this);
                        buttonsLayout.setOrientation(LinearLayout.HORIZONTAL);
                        buttonsLayout.setPadding(0, 20, 0, 0);

                        Button btnEdit = new Button(this);
                        btnEdit.setText("Edit");
                        btnEdit.setAllCaps(false);
                        btnEdit.setTextColor(Color.WHITE);
                        btnEdit.setBackgroundTintList(
                                android.content.res.ColorStateList.valueOf(
                                        Color.parseColor("#6C4AB6")
                                )
                        );

                        Button btnDelete = new Button(this);
                        btnDelete.setText("Delete");
                        btnDelete.setAllCaps(false);
                        btnDelete.setTextColor(Color.WHITE);
                        btnDelete.setBackgroundTintList(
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

                        buttonsLayout.addView(btnEdit, buttonParams);
                        buttonsLayout.addView(btnDelete, buttonParams);

                        card.addView(buttonsLayout);

                        LinearLayout.LayoutParams cardParams =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                );

                        cardParams.setMargins(0, 0, 0, 25);

                        mySkillsContainer.addView(card, cardParams);

                        String documentId = document.getId();

                        btnEdit.setOnClickListener(v ->
                                showEditDialog(
                                        documentId,
                                        name,
                                        category,
                                        description
                                )
                        );

                        btnDelete.setOnClickListener(v ->
                                confirmDelete(documentId, name)
                        );
                    }
                });
    }

    private void showEditDialog(
            String documentId,
            String oldName,
            String oldCategory,
            String oldDescription
    ) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etName = new EditText(this);
        etName.setHint("Skill Name");
        etName.setText(oldName != null ? oldName : "");

        EditText etCategory = new EditText(this);
        etCategory.setHint("Category");
        etCategory.setText(oldCategory != null ? oldCategory : "");

        EditText etDescription = new EditText(this);
        etDescription.setHint("Description");
        etDescription.setText(oldDescription != null ? oldDescription : "");
        etDescription.setMinLines(2);

        layout.addView(etName);
        layout.addView(etCategory);
        layout.addView(etDescription);

        new AlertDialog.Builder(this)
                .setTitle("Edit Skill")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String name = etName.getText().toString().trim();
                    String category = etCategory.getText().toString().trim();
                    String description =
                            etDescription.getText().toString().trim();

                    if (name.isEmpty() || category.isEmpty()
                            || description.isEmpty()) {

                        Toast.makeText(this,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection("skills")
                            .document(documentId)
                            .update(
                                    "skillName", name,
                                    "category", category,
                                    "description", description
                            )
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this,
                                            "Skill updated successfully!",
                                            Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Update failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(String documentId, String skillName) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Skill")
                .setMessage("Are you sure you want to delete "
                        + skillName + "?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    db.collection("skills")
                            .document(documentId)
                            .delete()
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this,
                                            "Skill deleted successfully!",
                                            Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Delete failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show()
                            );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
