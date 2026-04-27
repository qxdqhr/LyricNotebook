package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.CorpusItem;
import com.qhr.lyricnotebook.ui.TagSelectorView;

import java.util.ArrayList;
import java.util.List;

public class CorpusEditorActivity extends AppCompatActivity {
    private LocalDataStore store;
    private EditText etText;
    private EditText etNote;
    private TagSelectorView tagSelectorView;
    private Long editingId = null;
    private long[] defaultWorkIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_corpus_editor);
        store = LocalDataStore.getInstance(this);
        defaultWorkIds = getIntent().getLongArrayExtra("default_work_ids");

        etText = findViewById(R.id.et_editor_corpus_text);
        etNote = findViewById(R.id.et_editor_corpus_note);
        tagSelectorView = findViewById(R.id.tag_selector_corpus_editor);
        tagSelectorView.setTags(store.getTags());
        MaterialButton btnSave = findViewById(R.id.btn_editor_corpus_save);

        long id = getIntent().getLongExtra("corpus_id", -1L);
        if (id > 0) {
            editingId = id;
            loadCorpus(id);
            setTitle(R.string.corpus_edit_item);
        } else {
            setTitle(R.string.corpus_entry_add);
        }

        btnSave.setOnClickListener(v -> saveCorpus());
    }

    private void loadCorpus(long id) {
        for (CorpusItem item : store.getCorpusItems()) {
            if (item.getId() == id) {
                etText.setText(item.getText());
                etNote.setText(item.getNote());
                tagSelectorView.setSelectedTagIds(item.getTagIds());
                break;
            }
        }
    }

    private void saveCorpus() {
        String text = value(etText);
        String note = value(etNote);
        if (text.isEmpty()) {
            Toast.makeText(this, R.string.corpus_text_required, Toast.LENGTH_SHORT).show();
            return;
        }

        List<Long> tagIds = tagSelectorView.getSelectedTagIds();
        long now = System.currentTimeMillis();
        List<CorpusItem> items = new ArrayList<>(store.getCorpusItems());
        if (editingId == null) {
            List<Long> linkedWorkIds = new ArrayList<>();
            if (defaultWorkIds != null && defaultWorkIds.length > 0) {
                for (long workId : defaultWorkIds) {
                    linkedWorkIds.add(workId);
                }
            }
            items.add(0, new CorpusItem(now, text, note, tagIds, linkedWorkIds, now, now));
        } else {
            for (int i = 0; i < items.size(); i++) {
                CorpusItem item = items.get(i);
                if (item.getId() == editingId) {
                    items.set(i, new CorpusItem(
                            item.getId(),
                            text,
                            note,
                            tagIds,
                            item.getLinkedWorkIds(),
                            item.getCreatedAt(),
                            now
                    ));
                    break;
                }
            }
        }
        store.saveCorpusItems(items);
        finish();
    }

    private String value(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
