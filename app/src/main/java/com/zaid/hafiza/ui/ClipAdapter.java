package com.zaid.hafiza.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.databinding.ItemClipBinding;
import com.zaid.hafiza.databinding.ItemSectionBinding;
import com.zaid.hafiza.util.ClipType;
import com.zaid.hafiza.util.TimeAgo;

import java.util.HashSet;
import java.util.Set;

/** Renders the archive list: section headers plus one card per clip. */
public class ClipAdapter extends ListAdapter<ClipAdapter.Row, RecyclerView.ViewHolder> {

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_CLIP = 1;

    public interface Listener {
        void onCopy(ClipItem item);
        void onPin(ClipItem item);
        void onReveal(ClipItem item);
    }

    private final Listener listener;
    private final Set<Long> revealed = new HashSet<>();
    private boolean hideSensitive = true;

    public ClipAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setHideSensitive(boolean hide) { this.hideSensitive = hide; }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_SECTION) {
            return new SectionHolder(ItemSectionBinding.inflate(inflater, parent, false));
        }
        return new ClipHolder(ItemClipBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = getItem(position);
        if (holder instanceof SectionHolder) {
            ((SectionHolder) holder).binding.sectionTitle.setText(row.title);
        } else {
            bindClip((ClipHolder) holder, row.item);
        }
    }

    private void bindClip(ClipHolder holder, ClipItem item) {
        Context context = holder.itemView.getContext();
        ClipType type = ClipType.fromKey(item.type);
        int accent = ContextCompat.getColor(context, type.color);

        holder.binding.typeLabel.setText(type.label);
        holder.binding.typeLabel.setTextColor(accent);
        holder.binding.typeIcon.setImageResource(iconFor(type));
        holder.binding.typeIcon.setImageTintList(android.content.res.ColorStateList.valueOf(accent));

        String source = item.sourceLabel == null || item.sourceLabel.isEmpty()
                ? context.getString(R.string.source_unknown) : item.sourceLabel;
        holder.binding.source.setText(source);

        holder.binding.btnPin.setImageResource(item.pinned ? R.drawable.ic_pin_filled : R.drawable.ic_pin);

        boolean masked = item.sensitive && hideSensitive && !revealed.contains(item.id);
        if (masked) {
            holder.binding.body.setText(R.string.hidden_clip);
            holder.binding.body.setTypeface(Typeface.create(holder.binding.body.getTypeface(), Typeface.ITALIC));
            holder.binding.body.setTextDirection(View.TEXT_DIRECTION_LOCALE);
            holder.binding.body.setGravity(Gravity.START);
        } else {
            holder.binding.body.setText(item.text);
            applyTypeface(holder.binding.body, type);
        }

        holder.binding.time.setText(TimeAgo.format(item.createdAt, System.currentTimeMillis()));

        holder.binding.card.setCardBackgroundColor(ContextCompat.getColor(context,
                item.pinned ? R.color.md_surface_container_high : R.color.md_surface_container));
        holder.binding.card.setOnClickListener(v -> listener.onReveal(item));
        holder.binding.btnCopy.setOnClickListener(v -> listener.onCopy(item));
        holder.binding.btnPin.setOnClickListener(v -> listener.onPin(item));
    }

    private void applyTypeface(android.widget.TextView view, ClipType type) {
        Context context = view.getContext();
        boolean latin = type == ClipType.LINK || type == ClipType.NUMBER
                || type == ClipType.EMAIL || type == ClipType.CODE;
        if (latin) {
            Typeface face = ResourcesCompat.getFont(context, R.font.space_grotesk);
            view.setTypeface(face);
            view.setTextDirection(View.TEXT_DIRECTION_LTR);
            view.setGravity(Gravity.START);
        } else {
            Typeface face = ResourcesCompat.getFont(context, R.font.cairo);
            view.setTypeface(face);
            view.setTextDirection(View.TEXT_DIRECTION_LOCALE);
            view.setGravity(Gravity.START);
        }
    }

    private int iconFor(ClipType type) {
        switch (type) {
            case LINK: return R.drawable.ic_link;
            case NUMBER: return R.drawable.ic_phone;
            case EMAIL: return R.drawable.ic_mail;
            case CODE: return R.drawable.ic_code;
            default: return R.drawable.ic_text;
        }
    }

    public void reveal(long id) {
        if (revealed.contains(id)) revealed.remove(id); else revealed.add(id);
        for (int i = 0; i < getItemCount(); i++) {
            Row row = getItem(i);
            if (row.item != null && row.item.id == id) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    static class SectionHolder extends RecyclerView.ViewHolder {
        final ItemSectionBinding binding;
        SectionHolder(ItemSectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    static class ClipHolder extends RecyclerView.ViewHolder {
        final ItemClipBinding binding;
        ClipHolder(ItemClipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public static class Row {
        public final int type;
        public final String title;
        public final ClipItem item;

        private Row(int type, String title, ClipItem item) {
            this.type = type;
            this.title = title;
            this.item = item;
        }

        public static Row section(String title) { return new Row(TYPE_SECTION, title, null); }
        public static Row clip(ClipItem item) { return new Row(TYPE_CLIP, null, item); }
    }

    private static final DiffUtil.ItemCallback<Row> DIFF = new DiffUtil.ItemCallback<Row>() {
        @Override
        public boolean areItemsTheSame(@NonNull Row a, @NonNull Row b) {
            if (a.type != b.type) return false;
            if (a.type == TYPE_SECTION) return a.title.equals(b.title);
            return a.item.id == b.item.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Row a, @NonNull Row b) {
            if (a.type == TYPE_SECTION) return a.title.equals(b.title);
            return a.item.text.equals(b.item.text)
                    && a.item.pinned == b.item.pinned
                    && a.item.sensitive == b.item.sensitive
                    && a.item.type.equals(b.item.type);
        }
    };
}
