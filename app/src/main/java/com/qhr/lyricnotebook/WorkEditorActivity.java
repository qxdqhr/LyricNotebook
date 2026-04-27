package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.LyricWork;

import java.util.ArrayList;
import java.util.List;

public class WorkEditorActivity extends AppCompatActivity {
    private LocalDataStore store;
    private EditText etTitle;
    private EditText etContent;
    private RadioGroup rgStatus;
    private Long editingId = null;
    private String editingStatus = "draft";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_editor);
        store = LocalDataStore.getInstance(this);

        etTitle = findViewById(R.id.et_editor_work_title);
        etContent = findViewById(R.id.et_editor_work_content);
        rgStatus = findViewById(R.id.rg_editor_work_status);
        MaterialButton btnSave = findViewById(R.id.btn_editor_work_save);

        long id = getIntent().getLongExtra("work_id", -1L);
        if (id > 0) {
            editingId = id;
            loadWork(id);
            setTitle(R.string.lyric_edit_work);
        } else {
            setTitle(R.string.lyric_add_work);
        }

        btnSave.setOnClickListener(v -> saveWork());
    }

    private void loadWork(long id) {
        for (LyricWork work : store.getWorks()) {
            if (work.getId() == id) {
                etTitle.setText(work.getTitle());
                etContent.setText(work.getContent());
                editingStatus = work.getStatus();
                if ("editing".equals(editingStatus)) {
                    rgStatus.check(R.id.rb_work_status_editing);
                } else if ("finished".equals(editingStatus)) {
                    rgStatus.check(R.id.rb_work_status_finished);
                } else {
                    rgStatus.check(R.id.rb_work_status_draft);
                }
                break;
            }
        }
    }

    private void saveWork() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String content = etContent.getText() == null ? "" : etContent.getText().toString().trim();
        String status = selectedStatus();
        if (title.isEmpty()) {
            Toast.makeText(this, R.string.lyric_title_required, Toast.LENGTH_SHORT).show();
            return;
        }

        List<LyricWork> works = new ArrayList<>(store.getWorks());
        long now = System.currentTimeMillis();
        if (editingId == null) {
            works.add(0, new LyricWork(now, 1L, title, null, content, status, now, now));
        } else {
            for (int i = 0; i < works.size(); i++) {
                LyricWork work = works.get(i);
                if (work.getId() == editingId) {
                    works.set(i, new LyricWork(
                            work.getId(),
                            work.getCollectionId(),
                            title,
                            work.getTemplateId(),
                            content,
                            status,
                            work.getCreatedAt(),
                            now
                    ));
                    break;
                }
            }
        }
        store.saveWorks(works);
        finish();
    }

    private String selectedStatus() {
        int checkedId = rgStatus.getCheckedRadioButtonId();
        if (checkedId == R.id.rb_work_status_editing) {
            return "editing";
        }
        if (checkedId == R.id.rb_work_status_finished) {
            return "finished";
        }
        return "draft";
    }
}
