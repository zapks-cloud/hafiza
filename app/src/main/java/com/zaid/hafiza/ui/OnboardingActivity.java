package com.zaid.hafiza.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.Prefs;
import com.zaid.hafiza.databinding.ActivityOnboardingBinding;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class OnboardingActivity extends AppCompatActivity {

    private static final int[] ICONS = {R.drawable.ic_inbox, R.drawable.ic_search, R.drawable.ic_lock};
    private static final int[] TITLES = {R.string.onboard_1_title, R.string.onboard_2_title, R.string.onboard_3_title};
    private static final int[] BODIES = {R.string.onboard_1_body, R.string.onboard_2_body, R.string.onboard_3_body};

    @Inject Prefs prefs;
    private ActivityOnboardingBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.pager.setAdapter(new PageAdapter());
        buildDots(0);
        binding.pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                buildDots(position);
                binding.next.setText(position == ICONS.length - 1 ? R.string.onboard_start : R.string.onboard_next);
                binding.skip.setVisibility(position == ICONS.length - 1 ? View.INVISIBLE : View.VISIBLE);
            }
        });
        binding.next.setOnClickListener(v -> {
            int current = binding.pager.getCurrentItem();
            if (current < ICONS.length - 1) binding.pager.setCurrentItem(current + 1, true);
            else finishOnboarding();
        });
        binding.skip.setOnClickListener(v -> finishOnboarding());
    }

    private void buildDots(int selected) {
        binding.dots.removeAllViews();
        for (int i = 0; i < ICONS.length; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) getResources().getDimension(R.dimen.space_s),
                    (int) getResources().getDimension(R.dimen.space_s));
            params.setMarginEnd((int) getResources().getDimension(R.dimen.space_s));
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.bg_pill);
            dot.setAlpha(i == selected ? 1f : 0.35f);
            binding.dots.addView(dot);
        }
    }

    private void finishOnboarding() {
        prefs.setOnboardingDone(true);
        startActivity(new Intent(this, PermissionsActivity.class));
        finish();
    }

    private class PageAdapter extends RecyclerView.Adapter<PageAdapter.Holder> {
        @NonNull @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_onboarding, parent, false);
            return new Holder(view);
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            holder.icon.setImageResource(ICONS[position]);
            holder.title.setText(TITLES[position]);
            holder.body.setText(BODIES[position]);
        }

        @Override public int getItemCount() { return ICONS.length; }

        class Holder extends RecyclerView.ViewHolder {
            final ImageView icon;
            final TextView title;
            final TextView body;
            Holder(View view) {
                super(view);
                icon = view.findViewById(R.id.icon);
                title = view.findViewById(R.id.title);
                body = view.findViewById(R.id.body);
            }
        }
    }
}
