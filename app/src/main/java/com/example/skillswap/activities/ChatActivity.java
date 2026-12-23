package com.example.skillswap.activities;

import com.example.skillswap.R;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skillswap.R;
import com.example.skillswap.adapters.ChatAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerChat;
    private EditText etMessage;
    private MaterialButton btnSendMessage;
    protected ChatAdapter adapter;
    private List<ChatMessage> messageList;
    private FirebaseFirestore db;
    private String currentUserId, requestId;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        requestId = getIntent().getStringExtra("requestId");
        String otherUserName = getIntent().getStringExtra("otherUserName");
        String skillName = getIntent().getStringExtra("skillName");

        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView tvUser = findViewById(R.id.tvChatUserName);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) TextView tvSkill;
        tvSkill = findViewById(R.id.tvChatSkillName);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"}) ImageButton btnBack = findViewById(R.id.btnChatBack);

        tvUser.setText(otherUserName != null ? otherUserName : "SkillSwap Chat");
        tvSkill.setText(skillName != null ? "Skill: " + skillName : "Skill Exchange");
        btnBack.setOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        recyclerChat = findViewById(R.id.recyclerChat);
        etMessage = findViewById(R.id.etMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList, currentUserId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerChat.setLayoutManager(layoutManager);
        recyclerChat.setAdapter(adapter);

        if (requestId == null || requestId.isEmpty()) {
            Toast.makeText(this, "Invalid request chat", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        listenForMessages();

        btnSendMessage.setOnClickListener(v -> sendMessage());
    }

    private void listenForMessages() {
        db.collection("requests").document(requestId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    messageList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ChatMessage msg = doc.toObject(ChatMessage.class);
                        if (msg != null) messageList.add(msg);
                    }
                    adapter.notifyDataSetChanged();
                    if (!messageList.isEmpty()) {
                        recyclerChat.scrollToPosition(messageList.size() - 1);
                    }
                });
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        etMessage.setText("");
        ChatMessage msg = new ChatMessage(currentUserId, text, System.currentTimeMillis());

        db.collection("requests").document(requestId)
                .collection("messages")
                .add(msg);
    }
}