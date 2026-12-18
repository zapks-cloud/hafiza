package com.zaid.hafiza.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.card.MaterialCardView;
import com.zaid.hafiza.R;

/**
 * The type-filter row: one rounded pill per type. Built in code so checked and unchecked
 * states use explicit colours from the «ملف» palette instead of theme defaults.
 */
public final class FilterPills {

    /** null means "everything". */
    public static final String[] KEYS = {null, "TEXT", "LINK", "NUMBER", "EMAIL", "CODE"};

    private FilterPills() { }

    public interface OnFilterSelected {
        void onSelected(String typeKey);
    }

    public static void populate(Context context, LinearLayout row, OnFilterSelected callback) {
        int[] labels = {R.string.chip_all, R.string.chip_text, R.string.chip_link,
                R.string.chip_number, R.string.chip_email, R.string.chip_code};
        row.removeAllViews();
        for (int i = 0; i < labels.length; i++) {
            row.addView(createPill(context, context.getString(labels[i]), KEYS[i], i == 0, row, callback));
        }
    }

    private static View createPill(Context context, String label, String key, boolean checked,
                                   LinearLayout row, OnFilterSelected callback) {
        int paddingH = (int) context.getResources().getDimension(R.dimen.space_s);
        int paddingV = (int) context.getResources().getDimension(R.dimen.space_s);

        MaterialCardView pill = new MaterialCardView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginEnd((int) context.getResources().getDimension(R.dimen.space_xs));
        pill.setLayoutParams(params);
        pill.setCardElevation(0f);
        pill.setRadius(context.getResources().getDimension(R.dimen.radius_chip));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setTag(key);

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(R.dimen.text_caption));
        text.setTypeface(ResourcesCompat.getFont(context, R.font.cairo), Typeface.BOLD);
        text.setGravity(Gravity.CENTER_VERTICAL);
        text.setMinHeight((int) context.getResources().getDimension(R.dimen.min_touch));
        text.setPadding(paddingH, paddingV, paddingH, paddingV);
        pill.addView(text);

        applyState(context, pill, text, checked);

        pill.setOnClickListener(v -> {
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child instanceof MaterialCardView) {
                    MaterialCardView other = (MaterialCardView) child;
                    TextView otherText = (TextView) other.getChildAt(0);
                    applyState(context, other, otherText, other == pill);
                }
            }
            if (callback != null) callback.onSelected(key);
        });
        return pill;
    }

    private static void applyState(Context context, MaterialCardView pill, TextView text, boolean checked) {
        if (checked) {
            pill.setCardBackgroundColor(ContextCompat.getColor(context, R.color.md_primary));
            pill.setStrokeWidth(0);
            text.setTextColor(ContextCompat.getColor(context, R.color.md_on_primary));
        } else {
            pill.setCardBackgroundColor(ContextCompat.getColor(context, R.color.md_surface_container));
            pill.setStrokeWidth((int) context.getResources().getDimension(R.dimen.divider));
            pill.setStrokeColor(ContextCompat.getColor(context, R.color.md_outline));
            text.setTextColor(ContextCompat.getColor(context, R.color.md_on_surface_variant));
        }
    }
}
