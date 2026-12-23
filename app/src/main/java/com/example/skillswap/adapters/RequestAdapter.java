package com.example.skillswap.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skillswap.R;
import com.example.skillswap.activities.ChatActivity;
import com.example.skillswap.models.ExchangeRequest;

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private final List<ExchangeRequest> requestList;
    private final boolean incoming;
    private final OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(ExchangeRequest request);
        void onReject(ExchangeRequest request);
    }

    public RequestAdapter(
            List<ExchangeRequest> requestList,
            boolean incoming,
            OnRequestActionListener listener) {

        this.requestList = new ArrayList<>(requestList);
        this.incoming = incoming;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);

        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RequestViewHolder holder, int position) {

        ExchangeRequest request = requestList.get(position);

        holder.tvRequestSkill.setText(
                "Skill to Learn: " + safe(request.getSkillName())
        );

        String personName = incoming
                ? request.getSenderName()
                : request.getReceiverName();

        holder.tvRequestPerson.setText(
                (incoming ? "From: " : "To: ") + safe(personName)
        );

        holder.tvRequestOffered.setText(
                "Skill Offered: " + safe(request.getOfferedSkill())
        );

        holder.tvRequestMessage.setText(
                "Message: " + safe(request.getMessage())
        );

        String status = safe(request.getStatus());

        holder.tvRequestStatus.setText("Status: " + status);

        if (incoming && "Pending".equalsIgnoreCase(status)) {
            holder.requestActionButtons.setVisibility(View.VISIBLE);

            holder.btnAcceptRequest.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAccept(request);
                }
            });

            holder.btnRejectRequest.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReject(request);
                }
            });
        } else {
            holder.requestActionButtons.setVisibility(View.GONE);
        }

        // Show Chat Button if Request is Accepted
        if (holder.btnChatRequest != null) {
            if ("Accepted".equalsIgnoreCase(status)) {
                holder.btnChatRequest.setVisibility(View.VISIBLE);
                holder.btnChatRequest.setOnClickListener(v -> {
                    Context context = v.getContext();
                    Intent intent = new Intent(context, ChatActivity.class);
                    intent.putExtra("requestId", request.getRequestId());
                    intent.putExtra("otherUserName", safe(personName));
                    intent.putExtra("skillName", safe(request.getSkillName()));
                    context.startActivity(intent);
                });
            } else {
                holder.btnChatRequest.setVisibility(View.GONE);
            }
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not specified"
                : value;
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public void updateRequests(List<ExchangeRequest> newRequests) {
        requestList.clear();
        requestList.addAll(newRequests);
        notifyDataSetChanged();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {

        TextView tvRequestSkill;
        TextView tvRequestPerson;
        TextView tvRequestOffered;
        TextView tvRequestMessage;
        TextView tvRequestStatus;

        LinearLayout requestActionButtons;

        Button btnAcceptRequest;
        Button btnRejectRequest;
        Button btnChatRequest;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRequestSkill = itemView.findViewById(R.id.tvRequestSkill);
            tvRequestPerson = itemView.findViewById(R.id.tvRequestPerson);
            tvRequestOffered = itemView.findViewById(R.id.tvRequestOffered);
            tvRequestMessage = itemView.findViewById(R.id.tvRequestMessage);
            tvRequestStatus = itemView.findViewById(R.id.tvRequestStatus);

            requestActionButtons =
                    itemView.findViewById(R.id.requestActionButtons);

            btnAcceptRequest =
                    itemView.findViewById(R.id.btnAcceptRequest);

            btnRejectRequest =
                    itemView.findViewById(R.id.btnRejectRequest);

            btnChatRequest =
                    itemView.findViewById(R.id.btnChatRequest);
        }
    }
}
