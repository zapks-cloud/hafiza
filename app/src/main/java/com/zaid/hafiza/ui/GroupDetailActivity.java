package com.zaid.hafiza.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.zaid.hafiza.R;

public class GroupDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "groupId";
    public static final String EXTRA_NAME = "groupName";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_detail);
        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        String name = getIntent().getStringExtra(EXTRA_NAME);
        findViewById(R.id.back).setOnClickListener(v -> finish());
        if (savedInstanceState == null) {
            Fragment fragment = ClipListFragment.group(id, name);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment).commit();
        }
    }
}
