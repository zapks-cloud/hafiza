package com.zaid.hafiza.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.zaid.hafiza.BuildConfig;
import com.zaid.hafiza.R;
import com.zaid.hafiza.data.Prefs;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.FragmentSettingsBinding;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Consumer;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SettingsFragment extends Fragment {

    @Inject Prefs prefs;
    @Inject Repo repo;

    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        buildRows();
        return binding.getRoot();
    }

    private void buildRows() {
        LinearLayout rows = binding.rows;
        rows.removeAllViews();
        rows.addView(heading());
        rows.addView(switchRow(R.string.settings_auto, R.string.settings_auto_desc,
                prefs.autoSave(), checked -> prefs.setAutoSave(checked)));
        rows.addView(switchRow(R.string.settings_hide_sensitive, R.string.settings_hide_sensitive_desc,
                prefs.hideSensitive(), checked -> prefs.setHideSensitive(checked)));
        rows.addView(buttonRow(R.string.settings_min_length,
                String.format(Locale.ROOT, "%d", prefs.minLength()), v -> chooseMinLength()));
        rows.addView(buttonRow(R.string.settings_theme, themeLabel(), v -> chooseTheme()));
        rows.addView(buttonRow(R.string.settings_privacy, getString(R.string.settings_privacy_desc),
                v -> startActivity(new Intent(requireContext(), PrivacyActivity.class))));
        rows.addView(buttonRow(R.string.settings_clear, getString(R.string.settings_clear_confirm),
                v -> confirmClear()));
        rows.addView(aboutCard());
    }

    private View heading() {
        TextView view = new TextView(requireContext());
        view.setText(R.string.settings_title);
        view.setTextAppearance(R.style.Text_Hafiza_Display);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) getResources().getDimension(R.dimen.space_l);
        view.setLayoutParams(params);
        return view;
    }

    private String themeLabel() {
        int mode = prefs.themeMode();
        if (mode == 1) return getString(R.string.settings_theme_light);
        if (mode == 2) return getString(R.string.settings_theme_dark);
        return getString(R.string.settings_theme_system);
    }

    private void chooseTheme() {
        String[] options = {getString(R.string.settings_theme_system),
                getString(R.string.settings_theme_light), getString(R.string.settings_theme_dark)};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_theme)
                .setSingleChoiceItems(options, prefs.themeMode(), (dialog, which) -> {
                    prefs.setThemeMode(which);
                    AppCompatDelegate.setDefaultNightMode(which == 1 ? AppCompatDelegate.MODE_NIGHT_NO
                            : which == 2 ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    dialog.dismiss();
                    buildRows();
                })
                .show();
    }

    private void chooseMinLength() {
        int[] values = {1, 3, 5, 10};
        String[] labels = {"1", "3", "5", "10"};
        int index = 0;
        for (int i = 0; i < values.length; i++) if (values[i] == prefs.minLength()) index = i;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_min_length)
                .setSingleChoiceItems(labels, index, (dialog, which) -> {
                    prefs.setMinLength(values[which]);
                    dialog.dismiss();
                    buildRows();
                })
                .show();
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_clear)
                .setMessage(R.string.settings_clear_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> repo.clearAll())
                .show();
    }

    private View switchRow(int title, int description, boolean checked, Consumer<Boolean> onChange) {
        MaterialCardView card = baseCard();
        LinearLayout inner = innerRow();
        inner.addView(textBlock(title, getString(description)));
        MaterialSwitch toggle = new MaterialSwitch(requireContext());
        toggle.setThumbTintList(androidx.core.content.ContextCompat.getColorStateList(
                requireContext(), R.color.switch_thumb_tint));
        toggle.setTrackTintList(androidx.core.content.ContextCompat.getColorStateList(
                requireContext(), R.color.switch_track_tint));
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, value) -> onChange.accept(value));
        inner.addView(toggle);
        card.addView(inner);
        return card;
    }

    private View buttonRow(int title, String value, View.OnClickListener onClick) {
        MaterialCardView card = baseCard();
        LinearLayout inner = innerRow();
        inner.addView(textBlock(title, value));
        card.addView(inner);
        card.setOnClickListener(onClick);
        return card;
    }

    private View aboutCard() {
        MaterialCardView card = baseCard();
        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) getResources().getDimension(R.dimen.space_l);
        inner.setPadding(pad, pad, pad, pad);
        inner.addView(textBlock(R.string.settings_about,
                String.format(Locale.ROOT, getString(R.string.about_version), BuildConfig.VERSION_NAME)
                        + "\n" + getString(R.string.about_body)));
        card.addView(inner);
        return card;
    }

    private LinearLayout innerRow() {
        LinearLayout inner = new LinearLayout(requireContext());
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int pad = (int) getResources().getDimension(R.dimen.space_l);
        inner.setPadding(pad, pad, pad, pad);
        inner.setMinimumHeight((int) getResources().getDimension(R.dimen.min_touch));
        return inner;
    }

    private LinearLayout textBlock(int title, String description) {
        LinearLayout texts = new LinearLayout(requireContext());
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView titleView = new TextView(requireContext());
        titleView.setText(title);
        titleView.setTextAppearance(R.style.Text_Hafiza_Body);
        texts.addView(titleView);
        if (description != null && !description.isEmpty()) {
            TextView desc = new TextView(requireContext());
            desc.setText(description);
            desc.setTextAppearance(R.style.Text_Hafiza_Caption);
            texts.addView(desc);
        }
        return texts;
    }

    private MaterialCardView baseCard() {
        MaterialCardView card = new MaterialCardView(requireContext());
        card.setCardElevation(0f);
        card.setRadius(getResources().getDimension(R.dimen.radius_card));
        card.setCardBackgroundColor(requireContext().getColor(R.color.md_surface_container));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) getResources().getDimension(R.dimen.space_m);
        card.setLayoutParams(params);
        return card;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
