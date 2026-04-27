package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.CorpusItem;
import com.qhr.lyricnotebook.model.Tag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TagManageActivity extends AppCompatActivity {
    private LocalDataStore store;
    private LinearLayout tagContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tag_manage);
        setTitle(R.string.corpus_manage_tag_dialog_title);

        store = LocalDataStore.getInstance(this);
        tagContainer = findViewById(R.id.layout_tag_rows);
        MaterialButton btnAdd = findViewById(R.id.btn_tag_add_row);
        MaterialButton btnSave = findViewById(R.id.btn_tag_save_all);

        for (Tag tag : store.getTags()) {
            addTagRow(tag.getId(), tag.getName(), false);
        }
        btnAdd.setOnClickListener(v -> addTagRow(store.nextTagId(), "", true));
        btnSave.setOnClickListener(v -> saveTags());
    }

    private void addTagRow(long id, String name, boolean isNew) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_tag_row, tagContainer, false);
        EditText etName = row.findViewById(R.id.et_tag_row_name);
        MaterialButton btnDelete = row.findViewById(R.id.btn_tag_row_delete);
        etName.setText(name);
        row.setTag(id);
        row.setContentDescription(isNew ? "new" : "existing");
        btnDelete.setOnClickListener(v -> tagContainer.removeView(row));
        tagContainer.addView(row);
    }

    private void saveTags() {
        if (tagContainer.getChildCount() == 0) {
            Toast.makeText(this, R.string.corpus_tag_need_one, Toast.LENGTH_SHORT).show();
            return;
        }
        List<Tag> original = store.getTags();
        Set<Long> originalIds = new HashSet<>();
        for (Tag tag : original) {
            originalIds.add(tag.getId());
        }

        List<Tag> updated = new ArrayList<>();
        for (int i = 0; i < tagContainer.getChildCount(); i++) {
            View row = tagContainer.getChildAt(i);
            EditText etName = row.findViewById(R.id.et_tag_row_name);
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, R.string.corpus_tag_name_required, Toast.LENGTH_SHORT).show();
                return;
            }
            long id = (Long) row.getTag();
            updated.add(new Tag(id, name, "#666666"));
        }
        store.saveTags(updated);

        Set<Long> updatedIds = new HashSet<>();
        for (Tag tag : updated) {
            updatedIds.add(tag.getId());
        }
        Set<Long> removedIds = new HashSet<>(originalIds);
        removedIds.removeAll(updatedIds);
        if (!removedIds.isEmpty()) {
            normalizeCorpusTags(removedIds);
        }
        finish();
    }

    private void normalizeCorpusTags(Set<Long> removedTagIds) {
        List<CorpusItem> items = store.getCorpusItems();
        List<CorpusItem> updatedItems = new ArrayList<>();
        for (CorpusItem item : items) {
            List<Long> nextTags = new ArrayList<>();
            for (Long tagId : item.getTagIds()) {
                if (!removedTagIds.contains(tagId)) {
                    nextTags.add(tagId);
                }
            }
            updatedItems.add(new CorpusItem(
                    item.getId(),
                    item.getText(),
                    item.getNote(),
                    nextTags,
                    item.getLinkedWorkIds(),
                    item.getCreatedAt(),
                    item.getUpdatedAt()
            ));
        }
        store.saveCorpusItems(updatedItems);
    }
}
