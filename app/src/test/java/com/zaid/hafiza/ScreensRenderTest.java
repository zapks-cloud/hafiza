package com.zaid.hafiza;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.test.core.app.ApplicationProvider;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.zaid.hafiza.data.ClipGroup;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.databinding.ActivityMainBinding;
import com.zaid.hafiza.databinding.ActivityPrivacyBinding;
import com.zaid.hafiza.databinding.ActivitySearchBinding;
import com.zaid.hafiza.databinding.FragmentBackupBinding;
import com.zaid.hafiza.databinding.FragmentClipListBinding;
import com.zaid.hafiza.databinding.FragmentGroupsBinding;
import com.zaid.hafiza.databinding.FragmentSettingsBinding;
import com.zaid.hafiza.databinding.ItemSourceBinding;
import com.zaid.hafiza.ui.ClipAdapter;
import com.zaid.hafiza.ui.FilterPills;
import com.zaid.hafiza.ui.GroupAdapter;
import com.zaid.hafiza.ui.ListInsets;
import com.zaid.hafiza.util.TimeAgo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Renders the real layouts with the real fonts to PNGs. Not device screenshots. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "ar-rSA-ldrtl-xxhdpi")
public class ScreensRenderTest {

    private static final int W = 1080;
    private static final int H = 1920;

    private ContextThemeWrapper themed(boolean night) {
        Application app = ApplicationProvider.getApplicationContext();
        Configuration config = new Configuration(app.getResources().getConfiguration());
        int mode = night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | mode;
        return new ContextThemeWrapper(app.createConfigurationContext(config), R.style.Theme_Hafiza);
    }

    private void shoot(ContextThemeWrapper themed, View root, String name) throws IOException {
        shoot(themed, root, name, W, H);
    }

    private void shoot(ContextThemeWrapper themed, View root, String name, int w, int h)
            throws IOException {
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding(0, 63, 0, 48);
        int exactW = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY);
        int exactH = View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY);
        root.measure(exactW, exactH);
        root.layout(0, 0, w, h);
        ShadowLooper.idleMainLooper();
        root.measure(exactW, exactH);
        root.layout(0, 0, w, h);
        ShadowLooper.idleMainLooper();

        TypedValue bg = new TypedValue();
        themed.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurface, bg, true);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(bg.data);
        root.draw(canvas);
        File dir = new File("/downloads/screens");
        dir.mkdirs();
        try (FileOutputStream out = new FileOutputStream(new File(dir, name + ".png"))) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }

    private static ClipItem item(long id, String text, String type, String source, boolean pinned,
                                 long minutesAgo) {
        ClipItem clip = ClipItem.of(text, type, "com.demo", source,
                System.currentTimeMillis() - minutesAgo * 60_000L);
        clip.id = id;
        clip.pinned = pinned;
        return clip;
    }

    private void populate(FragmentClipListBinding binding, ContextThemeWrapper themed) {
        FilterPills.populate(themed, binding.chips, null);
        ClipAdapter adapter = new ClipAdapter(new ClipAdapter.Listener() {
            @Override public void onCopy(ClipItem i) { }
            @Override public void onPin(ClipItem i) { }
            @Override public void onReveal(ClipItem i) { }
        });
        binding.list.setLayoutManager(new LinearLayoutManager(themed));
        binding.list.setAdapter(adapter);
        ListInsets.apply(binding.list, themed.getResources());

        List<ClipItem> items = new ArrayList<>();
        items.add(item(1, "https://ar.wikipedia.org/wiki/ابن_بطوطة", "LINK", "المتصفح", true, 2));
        items.add(item(2, "اجتماع الفريق الأحد الساعة 10:00 صباحًا، الطابق الثالث، قاعة ب.", "TEXT", "واتساب", true, 6));
        items.add(item(3, "+212 661 23 45 67", "NUMBER", "الرسائل", false, 60));
        items.add(item(4, "khadija.benali@example.ma", "EMAIL", "جيميل", false, 145));

        List<ClipAdapter.Row> rows = new ArrayList<>();
        rows.add(ClipAdapter.Row.section(themed.getString(R.string.section_pinned)));
        rows.add(ClipAdapter.Row.clip(items.get(0)));
        rows.add(ClipAdapter.Row.clip(items.get(1)));
        rows.add(ClipAdapter.Row.section(themed.getString(R.string.section_all)));
        rows.add(ClipAdapter.Row.clip(items.get(2)));
        rows.add(ClipAdapter.Row.clip(items.get(3)));
        adapter.submitList(rows);
        binding.count.setText(String.format(Locale.ROOT, themed.getString(R.string.count_items), items.size()));
        binding.syncText.setText(themed.getString(R.string.sync_on) + " · "
                + themed.getString(R.string.sync_last,
                TimeAgo.format(items.get(0).createdAt, System.currentTimeMillis())));
    }

    @Test
    public void renderScreens() throws IOException {
        ContextThemeWrapper light = themed(false);
        LayoutInflater inflater = LayoutInflater.from(light);

        ActivityMainBinding main = ActivityMainBinding.inflate(inflater, null, false);
        FragmentClipListBinding list = FragmentClipListBinding.inflate(inflater, null, false);
        populate(list, light);
        ((ViewGroup) main.getRoot()).addView(list.getRoot(), 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        shoot(light, main.getRoot(), "main-light");

        ContextThemeWrapper dark = themed(true);
        LayoutInflater darkInflater = LayoutInflater.from(dark);
        ActivityMainBinding mainDark = ActivityMainBinding.inflate(darkInflater, null, false);
        FragmentClipListBinding listDark = FragmentClipListBinding.inflate(darkInflater, null, false);
        populate(listDark, dark);
        ((ViewGroup) mainDark.getRoot()).addView(listDark.getRoot(), 0, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        shoot(dark, mainDark.getRoot(), "main-dark");

        shoot(light, inflater.inflate(R.layout.activity_splash, null, false), "splash");

        View page = inflater.inflate(R.layout.item_onboarding, null, false);
        ((android.widget.TextView) page.findViewById(R.id.title)).setText(R.string.onboard_1_title);
        ((android.widget.TextView) page.findViewById(R.id.body)).setText(R.string.onboard_1_body);
        shoot(light, page, "onboarding");

        shoot(light, inflater.inflate(R.layout.activity_permissions, null, false), "permissions");
        shoot(light, inflater.inflate(R.layout.activity_permissions, null, false),
                "permissions-320dp", 960, 1920);

        View detail = inflater.inflate(R.layout.activity_detail, null, false);
        ((android.widget.TextView) detail.findViewById(R.id.body)).setText(
                "اجتماع الفريق الأحد الساعة 10:00 صباحًا، الطابق الثالث، قاعة ب. الحضور: خديجة، عمر، سلمى.");
        ((android.widget.TextView) detail.findViewById(R.id.type_value)).setText(R.string.type_text);
        ((android.widget.TextView) detail.findViewById(R.id.source_value)).setText("واتساب");
        ((android.widget.TextView) detail.findViewById(R.id.time_value)).setText("قبل 6 دقيقة · 18 ديسمبر 2026");
        shoot(light, detail, "detail");

        // Groups screen inside the app shell.
        FragmentGroupsBinding groups = FragmentGroupsBinding.inflate(inflater, null, false);
        GroupAdapter groupAdapter = new GroupAdapter(g -> { });
        groups.list.setLayoutManager(new LinearLayoutManager(light));
        groups.list.setAdapter(groupAdapter);
        List<ClipGroup> groupItems = new ArrayList<>();
        groupItems.add(group(1, "عمل", "#5B4BD6"));
        groupItems.add(group(2, "روابط", "#2E8F7A"));
        groupItems.add(group(3, "مشتريات", "#C4693B"));
        groupItems.add(group(4, "أفكار", "#8A6BC1"));
        groupAdapter.submitList(groupItems);
        shoot(light, shell(light, groups.getRoot(), R.id.nav_groups, false), "groups");

        // Settings screen inside the app shell (rows are built in code, mirrored here).
        FragmentSettingsBinding settings = FragmentSettingsBinding.inflate(inflater, null, false);
        settingsRows(light, settings.rows);
        shoot(light, shell(light, settings.getRoot(), R.id.nav_settings, false), "settings");

        // Backup screen inside the app shell.
        FragmentBackupBinding backup = FragmentBackupBinding.inflate(inflater, null, false);
        backup.counts.setText(String.format(Locale.ROOT, light.getString(R.string.backup_counts), 128));
        backup.status.setText(R.string.backup_done);
        shoot(light, shell(light, backup.getRoot(), R.id.nav_backup, false), "backup");

        // Privacy screen (separate activity).
        ActivityPrivacyBinding privacy = ActivityPrivacyBinding.inflate(inflater, null, false);
        privacy.hideSensitive.setChecked(true);
        SourceAdapter sources = new SourceAdapter();
        privacy.list.setLayoutManager(new LinearLayoutManager(light));
        privacy.list.setAdapter(sources);
        List<String> sourceRows = new ArrayList<>();
        sourceRows.add("البنك");
        sourceRows.add("واتساب");
        sourceRows.add("مدير كلمات المرور");
        sources.submitList(sourceRows);
        shoot(light, privacy.getRoot(), "privacy");

        // Standalone search screen (separate activity, shared list fragment in search mode).
        ActivitySearchBinding search = ActivitySearchBinding.inflate(inflater, null, false);
        FragmentClipListBinding searchList = FragmentClipListBinding.inflate(inflater, null, false);
        populate(searchList, light);
        searchList.title.setVisibility(View.GONE);
        searchList.syncStrip.setVisibility(View.GONE);
        ConstraintLayout.LayoutParams searchParams = new ConstraintLayout.LayoutParams(0, 0);
        searchParams.topToBottom = R.id.back;
        searchParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        searchParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        searchParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        search.getRoot().addView(searchList.getRoot(), 0, searchParams);
        shoot(light, search.getRoot(), "search");
    }

    private static ClipGroup group(long id, String name, String color) {
        ClipGroup group = new ClipGroup();
        group.id = id;
        group.name = name;
        group.colorHex = color;
        return group;
    }

    private ViewGroup shell(ContextThemeWrapper themed, View content, int navId, boolean fab) {
        ActivityMainBinding main = ActivityMainBinding.inflate(LayoutInflater.from(themed), null, false);
        androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams contentParams =
                new androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        contentParams.bottomMargin = (int) themed.getResources().getDimension(R.dimen.nav_height)
                + (int) themed.getResources().getDimension(R.dimen.space_l);
        ((ViewGroup) main.getRoot()).addView(content, 0, contentParams);
        main.bottomNav.setSelectedItemId(navId);
        main.fab.setVisibility(fab ? View.VISIBLE : View.GONE);
        return main.getRoot();
    }

    /** Mirrors the row structure SettingsFragment builds in code, with the same styles. */
    private void settingsRows(ContextThemeWrapper themed, LinearLayout rows) {
        rows.removeAllViews();
        TextView heading = new TextView(themed);
        heading.setText(R.string.settings_title);
        heading.setTextAppearance(R.style.Text_Hafiza_Display);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.bottomMargin = dp(themed, R.dimen.space_l);
        heading.setLayoutParams(headingParams);
        rows.addView(heading);

        rows.addView(switchRow(themed, R.string.settings_auto, R.string.settings_auto_desc, true));
        rows.addView(switchRow(themed, R.string.settings_hide_sensitive,
                R.string.settings_hide_sensitive_desc, false));
        rows.addView(textRow(themed, R.string.settings_min_length, "3"));
        rows.addView(textRow(themed, R.string.settings_theme, themed.getString(R.string.settings_theme_system)));
        rows.addView(textRow(themed, R.string.settings_privacy,
                themed.getString(R.string.settings_privacy_desc)));
        rows.addView(textRow(themed, R.string.settings_clear,
                themed.getString(R.string.settings_clear_confirm)));

        MaterialCardView about = card(themed);
        LinearLayout inner = new LinearLayout(themed);
        inner.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(themed, R.dimen.space_l);
        inner.setPadding(pad, pad, pad, pad);
        inner.addView(textBlock(themed, R.string.settings_about,
                themed.getString(R.string.about_version, "1.0.0") + "\n"
                        + themed.getString(R.string.about_body)));
        about.addView(inner);
        rows.addView(about);
    }

    private int dp(ContextThemeWrapper themed, int dimen) {
        return (int) themed.getResources().getDimension(dimen);
    }

    private MaterialCardView card(ContextThemeWrapper themed) {
        MaterialCardView card = new MaterialCardView(themed);
        card.setCardElevation(0f);
        card.setRadius(dp(themed, R.dimen.radius_card));
        card.setCardBackgroundColor(themed.getColor(R.color.md_surface_container));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(themed, R.dimen.space_m);
        card.setLayoutParams(params);
        return card;
    }

    private LinearLayout innerRow(ContextThemeWrapper themed) {
        LinearLayout inner = new LinearLayout(themed);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int pad = dp(themed, R.dimen.space_l);
        inner.setPadding(pad, pad, pad, pad);
        inner.setMinimumHeight(dp(themed, R.dimen.min_touch));
        return inner;
    }

    private LinearLayout textBlock(ContextThemeWrapper themed, int title, String description) {
        LinearLayout texts = new LinearLayout(themed);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(themed);
        titleView.setText(title);
        titleView.setTextAppearance(R.style.Text_Hafiza_Body);
        texts.addView(titleView);
        if (description != null && !description.isEmpty()) {
            TextView desc = new TextView(themed);
            desc.setText(description);
            desc.setTextAppearance(R.style.Text_Hafiza_Caption);
            texts.addView(desc);
        }
        return texts;
    }

    private View switchRow(ContextThemeWrapper themed, int title, int description, boolean checked) {
        MaterialCardView card = card(themed);
        LinearLayout inner = innerRow(themed);
        inner.addView(textBlock(themed, title, themed.getString(description)));
        MaterialSwitch toggle = new MaterialSwitch(themed);
        toggle.setThumbTintList(themed.getColorStateList(R.color.switch_thumb_tint));
        toggle.setTrackTintList(themed.getColorStateList(R.color.switch_track_tint));
        toggle.setChecked(checked);
        inner.addView(toggle);
        card.addView(inner);
        return card;
    }

    private View textRow(ContextThemeWrapper themed, int title, String value) {
        MaterialCardView card = card(themed);
        LinearLayout inner = innerRow(themed);
        inner.addView(textBlock(themed, title, value));
        card.addView(inner);
        return card;
    }

    private static class SourceAdapter extends ListAdapter<String, SourceAdapter.Holder> {
        SourceAdapter() { super(DIFF); }

        @NonNull @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(ItemSourceBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            holder.binding.toggle.setText(getItem(position));
        }

        static class Holder extends RecyclerView.ViewHolder {
            final ItemSourceBinding binding;
            Holder(ItemSourceBinding binding) { super(binding.getRoot()); this.binding = binding; }
        }

        private static final DiffUtil.ItemCallback<String> DIFF = new DiffUtil.ItemCallback<String>() {
            @Override public boolean areItemsTheSame(@NonNull String a, @NonNull String b) { return a.equals(b); }
            @Override public boolean areContentsTheSame(@NonNull String a, @NonNull String b) { return a.equals(b); }
        };
    }
}
