package com.zaid.hafiza.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.zaid.hafiza.data.ClipGroup;
import com.zaid.hafiza.databinding.ItemGroupBinding;

public class GroupAdapter extends ListAdapter<ClipGroup, GroupAdapter.Holder> {

    public interface OnGroupClick { void onClick(ClipGroup group); }

    private final OnGroupClick listener;

    public GroupAdapter(OnGroupClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemGroupBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ClipGroup group = getItem(position);
        holder.binding.name.setText(group.name);
        try {
            holder.binding.dot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(group.colorHex)));
        } catch (IllegalArgumentException ignored) {
            holder.binding.dot.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5B4BD6")));
        }
        holder.binding.card.setOnClickListener(v -> listener.onClick(group));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemGroupBinding binding;
        Holder(ItemGroupBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private static final DiffUtil.ItemCallback<ClipGroup> DIFF = new DiffUtil.ItemCallback<ClipGroup>() {
        @Override public boolean areItemsTheSame(@NonNull ClipGroup a, @NonNull ClipGroup b) {
            return a.id == b.id;
        }
        @Override public boolean areContentsTheSame(@NonNull ClipGroup a, @NonNull ClipGroup b) {
            return a.name.equals(b.name) && a.colorHex.equals(b.colorHex);
        }
    };
}
