package com.zaid.hafiza.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.data.Prefs;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.FragmentClipListBinding;
import com.zaid.hafiza.util.TimeAgo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/** The archive list. One fragment serves the whole archive, the pinned tab and a single group. */
@AndroidEntryPoint
public class ClipListFragment extends Fragment implements ClipAdapter.Listener {

    public static final String MODE_ALL = "all";
    public static final String MODE_PINNED = "pinned";
    public static final String MODE_GROUP = "group";
    public static final String MODE_SEARCH = "search";

    private static final String ARG_MODE = "mode";
    private static final String ARG_GROUP = "groupId";
    private static final String ARG_TITLE = "title";

    @Inject Repo repo;
    @Inject Prefs prefs;

    private FragmentClipListBinding binding;
    private ClipAdapter adapter;
    private String query = "";
    private String typeFilter;
    private String mode = MODE_ALL;
    private long groupId = -1;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public static ClipListFragment all() { return build(MODE_ALL, -1, null); }

    public static ClipListFragment pinned() {
        return build(MODE_PINNED, -1, null);
    }

    public static ClipListFragment search() {
        return build(MODE_SEARCH, -1, null);
    }

    public static ClipListFragment group(long id, String title) {
        return build(MODE_GROUP, id, title);
    }

    private static ClipListFragment build(String mode, long groupId, String title) {
        ClipListFragment fragment = new ClipListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MODE, mode);
        args.putLong(ARG_GROUP, groupId);
        if (title != null) args.putString(ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentClipListBinding.inflate(inflater, container, false);
        if (getArguments() != null) {
            mode = getArguments().getString(ARG_MODE, MODE_ALL);
            groupId = getArguments().getLong(ARG_GROUP, -1);
        }
        binding.title.setText(titleFor());
        if (MODE_SEARCH.equals(mode)) {
            binding.title.setVisibility(View.GONE);
            binding.syncStrip.setVisibility(View.GONE);
            binding.searchInput.requestFocus();
        } else if (MODE_ALL.equals(mode)) {
            // Home's field is an entry point: tapping it opens the full search screen.
            binding.searchInput.setFocusable(false);
            binding.searchInput.setClickable(false);
            View.OnClickListener openSearch = v -> startActivity(
                    new Intent(requireContext(), SearchActivity.class));
            binding.searchCard.setOnClickListener(openSearch);
            binding.searchPlaceholder.setOnClickListener(openSearch);
        }
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ClipAdapter(this);
        adapter.setHideSensitive(prefs.hideSensitive());
        binding.list.setAdapter(adapter);
        ListInsets.apply(binding.list, getResources());

        FilterPills.populate(requireContext(), binding.chips, key -> {
            typeFilter = key;
            render();
        });
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim();
                binding.searchPlaceholder.setVisibility(query.isEmpty() ? View.VISIBLE : View.GONE);
                render();
            }
        });
        binding.searchPlaceholder.setOnClickListener(v -> {
            if (MODE_ALL.equals(mode)) return;
            binding.searchInput.requestFocus();
            ((android.view.inputmethod.InputMethodManager) requireContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(binding.searchInput, 0);
        });
        binding.emptyAction.setOnClickListener(v -> repo.saveClipboardNow(requireContext(), stored ->
                Toast.makeText(requireContext(), stored ? R.string.saved_ok : R.string.saved_duplicate,
                        Toast.LENGTH_SHORT).show()));
        binding.errorAction.setOnClickListener(v -> observe());

        observe();
        return binding.getRoot();
    }

    private String titleFor() {
        if (MODE_SEARCH.equals(mode)) return getString(R.string.search_title);
        if (MODE_PINNED.equals(mode)) return getString(R.string.title_pinned);
        if (MODE_GROUP.equals(mode) && getArguments() != null
                && getArguments().getString(ARG_TITLE) != null) {
            return getArguments().getString(ARG_TITLE);
        }
        return getString(R.string.home_title);
    }

    private void observe() {
        binding.stateLoading.setVisibility(View.VISIBLE);
        binding.stateError.setVisibility(View.GONE);
        io.execute(() -> {
            try {
                repo.dao().countNow();
                if (getActivity() != null) getActivity().runOnUiThread(() -> {
                    if (binding == null) return;
                    repo.all().observe(getViewLifecycleOwner(), items -> {
                        current = items;
                        render();
                    });
                });
            } catch (RuntimeException e) {
                if (getActivity() != null) getActivity().runOnUiThread(() -> {
                    if (binding == null) return;
                    binding.stateLoading.setVisibility(View.GONE);
                    binding.stateError.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private List<ClipItem> current;

    private void render() {
        if (binding == null) return;
        if (current == null) return;
        List<ClipItem> visible = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        for (ClipItem item : current) {
            if (MODE_PINNED.equals(mode) && !item.pinned) continue;
            if (MODE_GROUP.equals(mode) && (item.groupId == null || item.groupId != groupId)) continue;
            if (typeFilter != null && !typeFilter.equals(item.type)) continue;
            if (!needle.isEmpty() && !item.text.toLowerCase(Locale.ROOT).contains(needle)) continue;
            visible.add(item);
        }

        binding.stateLoading.setVisibility(View.GONE);
        binding.stateError.setVisibility(View.GONE);
        boolean empty = visible.isEmpty();
        binding.stateEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.list.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);
        binding.emptyAction.setVisibility(MODE_ALL.equals(mode) && current.isEmpty()
                ? View.VISIBLE : View.GONE);
        boolean filtered = !current.isEmpty();
        binding.emptyTitleHint.setText(filtered ? R.string.state_filter_empty_title : R.string.state_empty_title);
        binding.emptyBodyHint.setText(filtered ? R.string.state_filter_empty_body : R.string.state_empty_body);

        binding.count.setText(String.format(Locale.ROOT, getString(R.string.count_items), visible.size()));
        adapter.submitList(buildRows(visible));
        updateStrip(visible);
    }

    private List<ClipAdapter.Row> buildRows(List<ClipItem> items) {
        List<ClipAdapter.Row> rows = new ArrayList<>();
        List<ClipItem> pinned = new ArrayList<>();
        List<ClipItem> rest = new ArrayList<>();
        for (ClipItem item : items) (item.pinned ? pinned : rest).add(item);
        if (!pinned.isEmpty() && !MODE_PINNED.equals(mode)) {
            rows.add(ClipAdapter.Row.section(getString(R.string.section_pinned)));
            for (ClipItem item : pinned) rows.add(ClipAdapter.Row.clip(item));
            if (!rest.isEmpty()) rows.add(ClipAdapter.Row.section(getString(R.string.section_all)));
        }
        for (ClipItem item : rest) rows.add(ClipAdapter.Row.clip(item));
        return rows;
    }

    private void updateStrip(List<ClipItem> visible) {
        String status = prefs.autoSave() ? getString(R.string.sync_on) : getString(R.string.sync_off);
        String text = status;
        if (!visible.isEmpty()) {
            text = status + " · " + getString(R.string.sync_last,
                    TimeAgo.format(visible.get(0).createdAt, System.currentTimeMillis()));
        }
        binding.syncText.setText(text);
    }

    @Override
    public void onCopy(ClipItem item) {
        ClipboardManager manager = (ClipboardManager) requireContext()
                .getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager != null) {
            manager.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), item.text));
            Toast.makeText(requireContext(), R.string.copied_ok, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPin(ClipItem item) {
        repo.setPinned(item.id, !item.pinned);
        Toast.makeText(requireContext(), item.pinned ? R.string.unpinned_ok : R.string.pinned_ok,
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onReveal(ClipItem item) {
        if (item.sensitive && prefs.hideSensitive()) {
            adapter.reveal(item.id);
        } else {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ID, item.id);
            startActivity(intent);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
