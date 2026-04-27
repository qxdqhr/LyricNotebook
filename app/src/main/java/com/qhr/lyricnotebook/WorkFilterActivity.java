package com.qhr.lyricnotebook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.LyricWork;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkFilterActivity extends AppCompatActivity {
    private final List<LyricWork> works = new ArrayList<>();
    private final List<CheckBox> checkBoxes = new ArrayList<>();
    private final Set<Long> selectedIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_filter);
        setTitle(R.string.corpus_filter_work_dialog_title);

        LocalDataStore store = LocalDataStore.getInstance(this);
        works.clear();
        works.addAll(store.getWorks());

        long[] selected = getIntent().getLongArrayExtra("selected_work_ids");
        if (selected != null) {
            for (long id : selected) {
                selectedIds.add(id);
            }
        }

        LinearLayout container = findViewById(R.id.layout_work_filter_rows);
        MaterialButton btnApply = findViewById(R.id.btn_work_filter_apply);
        MaterialButton btnClear = findViewById(R.id.btn_work_filter_clear);

        for (LyricWork work : works) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(work.getTitle());
            checkBox.setChecked(selectedIds.contains(work.getId()));
            checkBoxes.add(checkBox);
            container.addView(checkBox);
        }

        btnClear.setOnClickListener(v -> {
            for (CheckBox checkBox : checkBoxes) {
                checkBox.setChecked(false);
            }
        });
        btnApply.setOnClickListener(v -> {
            ArrayList<Long> ids = new ArrayList<>();
            for (int i = 0; i < works.size(); i++) {
                if (checkBoxes.get(i).isChecked()) {
                    ids.add(works.get(i).getId());
                }
            }
            long[] values = new long[ids.size()];
            for (int i = 0; i < ids.size(); i++) {
                values[i] = ids.get(i);
            }
            Intent result = new Intent();
            result.putExtra("selected_work_ids", values);
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
