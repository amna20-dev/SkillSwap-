package com.example.skillswap.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skillswap.R;
import com.example.skillswap.models.Skill;

import java.util.ArrayList;
import java.util.List;

public class SkillAdapter extends RecyclerView.Adapter<SkillAdapter.SkillViewHolder> {

    private List<Skill> skillList;
    private List<Skill> fullSkillList;
    private OnSkillClickListener listener;

    public interface OnSkillClickListener {
        void onSkillClick(Skill skill);
    }

    public SkillAdapter(List<Skill> skillList, OnSkillClickListener listener) {
        this.skillList = new ArrayList<>(skillList);
        this.fullSkillList = new ArrayList<>(skillList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SkillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_skill, parent, false);

        return new SkillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SkillViewHolder holder, int position) {
        Skill skill = skillList.get(position);

        holder.tvSkillName.setText(skill.getSkillName());
        holder.tvSkillCategory.setText("Category: " + skill.getCategory());
        holder.tvSkillDescription.setText(skill.getDescription());
        holder.tvSkillOwner.setText("Offered by: " + skill.getUserName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSkillClick(skill);
            }
        });
    }

    @Override
    public int getItemCount() {
        return skillList.size();
    }

    public void filterList(String query) {
        skillList.clear();

        if (query == null || query.trim().isEmpty()) {
            skillList.addAll(fullSkillList);
        } else {
            String search = query.toLowerCase().trim();

            for (Skill skill : fullSkillList) {
                String name = skill.getSkillName() == null ? "" : skill.getSkillName();
                String category = skill.getCategory() == null ? "" : skill.getCategory();
                String description = skill.getDescription() == null ? "" : skill.getDescription();

                if (name.toLowerCase().contains(search)
                        || category.toLowerCase().contains(search)
                        || description.toLowerCase().contains(search)) {
                    skillList.add(skill);
                }
            }
        }

        notifyDataSetChanged();
    }

    public void updateSkills(List<Skill> newSkills) {
        fullSkillList.clear();
        fullSkillList.addAll(newSkills);

        skillList.clear();
        skillList.addAll(newSkills);

        notifyDataSetChanged();
    }

    public static class SkillViewHolder extends RecyclerView.ViewHolder {

        TextView tvSkillName, tvSkillCategory;
        TextView tvSkillDescription, tvSkillOwner;

        public SkillViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSkillName = itemView.findViewById(R.id.tvSkillName);
            tvSkillCategory = itemView.findViewById(R.id.tvSkillCategory);
            tvSkillDescription = itemView.findViewById(R.id.tvSkillDescription);
            tvSkillOwner = itemView.findViewById(R.id.tvSkillOwner);
        }
    }
}
