package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.text.Editable;
import android.content.Intent;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.CorpusItem;
import com.qhr.lyricnotebook.model.LyricWork;
import com.qhr.lyricnotebook.model.Tag;
import com.qhr.lyricnotebook.ui.TagSelectorView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CorpusFragment extends Fragment {
    private LocalDataStore store;
    private final List<CorpusItem> corpusItems = new ArrayList<>();
    private LinearLayout listContainer;
    private TextView emptyView;
    private EditText searchInput;
    private TagSelectorView tagSelectorView;
    private String appliedKeyword = "";
    private long selectedTagId = -1L;
    private final Set<Long> selectedWorkIds = new HashSet<>();
    private final List<Tag> tags = new ArrayList<>();
    private final List<LyricWork> works = new ArrayList<>();
    private final ActivityResultLauncher<Intent> workFilterLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != android.app.Activity.RESULT_OK || result.getData() == null) {
                    return;
                }
                long[] ids = result.getData().getLongArrayExtra("selected_work_ids");
                selectedWorkIds.clear();
                if (ids != null) {
                    for (long id : ids) {
                        selectedWorkIds.add(id);
                    }
                }
                renderCorpus();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_corpus, container, false);
        store = LocalDataStore.getInstance(requireContext());
        reloadData();

        searchInput = root.findViewById(R.id.et_corpus_search);
        listContainer = root.findViewById(R.id.layout_corpus_list);
        emptyView = root.findViewById(R.id.tv_corpus_empty);
        MaterialButton btnAdd = root.findViewById(R.id.btn_add_corpus);
        MaterialButton btnSearch = root.findViewById(R.id.btn_corpus_search);
        MaterialButton btnManageTags = root.findViewById(R.id.btn_manage_tags);
        MaterialButton btnFilterWork = root.findViewById(R.id.btn_filter_work);
        tagSelectorView = root.findViewById(R.id.tag_selector_corpus_filter);
        tagSelectorView.setTags(tags);
        tagSelectorView.setOnSelectionChangedListener(selectedIds -> {
            if (selectedIds.isEmpty()) {
                selectedTagId = -1L;
            } else {
                selectedTagId = selectedIds.iterator().next();
            }
            renderCorpus();
        });

        btnAdd.setOnClickListener(v -> openCorpusEditor(null));
        btnSearch.setOnClickListener(v -> {
            appliedKeyword = trimOrEmpty(searchInput.getText()).toLowerCase(Locale.getDefault());
            renderCorpus();
            hideKeyboard(searchInput);
        });
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                appliedKeyword = trimOrEmpty(searchInput.getText()).toLowerCase(Locale.getDefault());
                renderCorpus();
                hideKeyboard(searchInput);
                return true;
            }
            return false;
        });
        btnManageTags.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), TagManageActivity.class))
        );
        btnFilterWork.setOnClickListener(v -> openWorkFilterPage());

        renderCorpus();
        return root;
    }

    private void openCorpusEditor(@Nullable CorpusItem target) {
        Intent intent = new Intent(requireContext(), CorpusEditorActivity.class);
        if (target != null) {
            intent.putExtra("corpus_id", target.getId());
        } else if (!selectedWorkIds.isEmpty()) {
            long[] ids = new long[selectedWorkIds.size()];
            int i = 0;
            for (Long id : selectedWorkIds) {
                ids[i++] = id;
            }
            intent.putExtra("default_work_ids", ids);
        }
        startActivity(intent);
    }

    private void openWorkFilterPage() {
        if (works.isEmpty()) {
            Toast.makeText(requireContext(), R.string.corpus_no_work_for_filter, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(requireContext(), WorkFilterActivity.class);
        long[] ids = new long[selectedWorkIds.size()];
        int index = 0;
        for (Long id : selectedWorkIds) {
            ids[index++] = id;
        }
        intent.putExtra("selected_work_ids", ids);
        workFilterLauncher.launch(intent);
    }

    private void renderCorpus() {
        listContainer.removeAllViews();
        List<CorpusItem> filtered = getFilteredCorpus();
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        for (CorpusItem item : filtered) {
            listContainer.addView(createCorpusCard(item));
        }
    }

    private View createCorpusCard(CorpusItem item) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.topMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setRadius(dp(12));
        card.setUseCompatPadding(true);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView title = new TextView(requireContext());
        title.setText(item.getText());
        title.setTextSize(15);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tags = new TextView(requireContext());
        tags.setText(getString(R.string.corpus_tags_meta, tagLabel(item.getTagIds())));
        tags.setTextSize(12);
        tags.setTextColor(0xFF666666);
        tags.setPadding(0, dp(4), 0, 0);

        TextView note = new TextView(requireContext());
        note.setText(item.getNote().isEmpty() ? getString(R.string.corpus_empty_note) : item.getNote());
        note.setTextSize(14);
        note.setPadding(0, dp(10), 0, 0);

        TextView linkedWork = new TextView(requireContext());
        linkedWork.setText(getString(R.string.corpus_linked_work_meta, linkedWorkLabel(item.getLinkedWorkIds())));
        linkedWork.setTextSize(12);
        linkedWork.setTextColor(0xFF666666);
        linkedWork.setPadding(0, dp(8), 0, 0);

        content.addView(title);
        content.addView(tags);
        content.addView(note);
        content.addView(linkedWork);

        LinearLayout actionRow = new LinearLayout(requireContext());
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setPadding(0, dp(10), 0, 0);

        MaterialButton editButton = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        editButton.setText(R.string.common_edit);
        editButton.setOnClickListener(v -> openCorpusEditor(item));

        MaterialButton deleteButton = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        deleteParams.leftMargin = dp(8);
        deleteButton.setLayoutParams(deleteParams);
        deleteButton.setText(R.string.common_delete);
        deleteButton.setOnClickListener(v -> deleteCorpusItem(item));

        actionRow.addView(editButton);
        actionRow.addView(deleteButton);
        content.addView(actionRow);
        card.addView(content);
        return card;
    }

    private void deleteCorpusItem(CorpusItem target) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.corpus_delete_item)
                .setMessage(R.string.corpus_delete_item_confirm)
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_delete, (dialog, which) -> {
                    for (int i = corpusItems.size() - 1; i >= 0; i--) {
                        if (corpusItems.get(i).getId() == target.getId()) {
                            corpusItems.remove(i);
                        }
                    }
                    store.saveCorpusItems(corpusItems);
                    renderCorpus();
                })
                .show();
    }

    private List<CorpusItem> getFilteredCorpus() {
        List<CorpusItem> filtered = new ArrayList<>();
        String keyword = appliedKeyword;
        for (CorpusItem item : corpusItems) {
            boolean tagMatch = selectedTagId < 0 || item.getTagIds().contains(selectedTagId);
            boolean workMatch = selectedWorkIds.isEmpty() || intersects(item.getLinkedWorkIds(), selectedWorkIds);
            boolean keywordMatch = keyword.isEmpty()
                    || item.getText().toLowerCase(Locale.getDefault()).contains(keyword)
                    || item.getNote().toLowerCase(Locale.getDefault()).contains(keyword);
            if (tagMatch && workMatch && keywordMatch) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    private String tagLabel(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return getString(R.string.common_all);
        }
        List<String> labels = new ArrayList<>();
        for (Long id : ids) {
            String name = getTagNameById(id);
            if (!name.isEmpty()) {
                labels.add(name);
            }
        }
        return labels.isEmpty() ? getString(R.string.common_all) : android.text.TextUtils.join(" / ", labels);
    }

    private String linkedWorkLabel(List<Long> linkedWorkIds) {
        if (linkedWorkIds == null || linkedWorkIds.isEmpty()) {
            return getString(R.string.common_all);
        }
        List<String> labels = new ArrayList<>();
        for (Long linkedId : linkedWorkIds) {
            for (LyricWork work : works) {
                if (work.getId() == linkedId) {
                    labels.add(work.getTitle());
                    break;
                }
            }
        }
        return labels.isEmpty() ? getString(R.string.common_all) : android.text.TextUtils.join(" / ", labels);
    }

    private String getTagNameById(long id) {
        for (Tag tag : tags) {
            if (tag.getId() == id) {
                return tag.getName();
            }
        }
        return "";
    }

    private boolean intersects(List<Long> ids, Set<Long> selectedIds) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        for (Long id : ids) {
            if (selectedIds.contains(id)) {
                return true;
            }
        }
        return false;
    }

    private void reloadData() {
        corpusItems.clear();
        corpusItems.addAll(store.getCorpusItems());
        works.clear();
        works.addAll(store.getWorks());
        tags.clear();
        tags.addAll(store.getTags());
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadData();
        tagSelectorView.setTags(tags);
        if (selectedTagId < 0) {
            tagSelectorView.setSelectedTagIds(new ArrayList<>());
        } else {
            List<Long> selectedIds = new ArrayList<>();
            selectedIds.add(selectedTagId);
            tagSelectorView.setSelectedTagIds(selectedIds);
        }
        renderCorpus();
    }

    private String trimOrEmpty(Editable editable) {
        return editable == null ? "" : editable.toString().trim();
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (value * density);
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
