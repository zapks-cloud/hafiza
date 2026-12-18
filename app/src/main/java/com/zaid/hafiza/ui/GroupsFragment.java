package com.zaid.hafiza.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.zaid.hafiza.AppDatabaseHolder;
import com.zaid.hafiza.R;
import com.zaid.hafiza.databinding.FragmentGroupsBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class GroupsFragment extends Fragment {

    private FragmentGroupsBinding binding;
    private GroupAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentGroupsBinding.inflate(inflater, container, false);
        adapter = new GroupAdapter(group -> {
            Intent intent = new Intent(requireContext(), GroupDetailActivity.class);
            intent.putExtra(GroupDetailActivity.EXTRA_ID, group.id);
            intent.putExtra(GroupDetailActivity.EXTRA_NAME, group.name);
            startActivity(intent);
        });
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.list.setAdapter(adapter);
        binding.newGroup.setOnClickListener(v -> showCreateDialog());

        AppDatabaseHolder.groups(requireContext()).observe(getViewLifecycleOwner(), groups -> {
            adapter.submitList(groups);
            boolean empty = groups == null || groups.isEmpty();
            binding.empty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.list.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);
        });
        return binding.getRoot();
    }

    private void showCreateDialog() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.groups_name_hint);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.groups_new)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.groups_create, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) AppDatabaseHolder.createGroup(requireContext(), name);
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
