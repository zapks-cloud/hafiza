package com.zaid.hafiza.ui;

import android.content.res.Resources;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Keeps list content clear of the floating action button: bottom padding is the button's
 * own size plus one 16dp step, computed here so no literal spacing number appears in XML.
 */
public final class ListInsets {

    private ListInsets() { }

    public static void apply(RecyclerView list, Resources res) {
        int fab = (int) res.getDimension(com.zaid.hafiza.R.dimen.fab_size);
        int step = (int) res.getDimension(com.zaid.hafiza.R.dimen.space_l);
        list.setClipToPadding(true);
        list.setPadding(list.getPaddingStart(), list.getPaddingTop(),
                list.getPaddingEnd(), fab + step);
    }

    /** Bottom inset for the live status strip so it sits above the system navigation bar. */
    public static void applyStripInset(View strip, int bottomInset) {
        strip.setPadding(strip.getPaddingStart(), strip.getPaddingTop(),
                strip.getPaddingEnd(), bottomInset);
    }
}
