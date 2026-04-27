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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.qhr.lyricnotebook.data.LocalDataStore;
import com.qhr.lyricnotebook.model.LyricWork;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LyricFragment extends Fragment {
    private LocalDataStore store;
    private final List<LyricWork> works = new ArrayList<>();
    private LinearLayout listContainer;
    private TextView emptyView;
    private EditText searchInput;
    private String appliedKeyword = "";
    private String selectedStatus = "all";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_lyric, container, false);
        store = LocalDataStore.getInstance(requireContext());
        reloadWorks();

        searchInput = root.findViewById(R.id.et_lyric_search);
        listContainer = root.findViewById(R.id.layout_lyric_list);
        emptyView = root.findViewById(R.id.tv_lyric_empty);

        MaterialButton btnAddWork = root.findViewById(R.id.btn_add_work);
        MaterialButton btnSearch = root.findViewById(R.id.btn_lyric_search);
        MaterialButton btnTemplate = root.findViewById(R.id.btn_bind_template);
        Spinner statusSpinner = root.findViewById(R.id.spinner_lyric_status);
        String[] statusOptions = new String[]{
                getString(R.string.common_all),
                getString(R.string.lyric_status_draft),
                getString(R.string.lyric_status_editing),
                getString(R.string.lyric_status_finished)
        };
        statusSpinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusOptions));
        statusSpinner.setSelection(0);
        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 1) {
                    selectedStatus = "draft";
                } else if (position == 2) {
                    selectedStatus = "editing";
                } else if (position == 3) {
                    selectedStatus = "finished";
                } else {
                    selectedStatus = "all";
                }
                renderWorks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedStatus = "all";
                renderWorks();
            }
        });

        btnAddWork.setOnClickListener(v -> openWorkEditor(null));
        btnSearch.setOnClickListener(v -> {
            appliedKeyword = trimOrEmpty(searchInput.getText()).toLowerCase(Locale.getDefault());
            renderWorks();
            hideKeyboard(searchInput);
        });
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                appliedKeyword = trimOrEmpty(searchInput.getText()).toLowerCase(Locale.getDefault());
                renderWorks();
                hideKeyboard(searchInput);
                return true;
            }
            return false;
        });
        btnTemplate.setOnClickListener(v ->
                Toast.makeText(requireContext(), getString(R.string.todo_template_bind), Toast.LENGTH_SHORT).show()
        );
        renderWorks();
        return root;
    }

    private void openWorkEditor(@Nullable LyricWork work) {
        Intent intent = new Intent(requireContext(), WorkEditorActivity.class);
        if (work != null) {
            intent.putExtra("work_id", work.getId());
        }
        startActivity(intent);
    }

    private void deleteWork(LyricWork target) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.lyric_delete_work)
                .setMessage(R.string.lyric_delete_work_confirm)
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_delete, (dialog, which) -> {
                    for (int i = works.size() - 1; i >= 0; i--) {
                        if (works.get(i).getId() == target.getId()) {
                            works.remove(i);
                        }
                    }
                    persistWorks();
                    renderWorks();
                })
                .show();
    }

    private void renderWorks() {
        listContainer.removeAllViews();
        List<LyricWork> filtered = getFilteredWorks();
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        for (LyricWork work : filtered) {
            listContainer.addView(createWorkCard(work));
        }
    }

    private View createWorkCard(LyricWork work) {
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
        title.setText(work.getTitle());
        title.setTextSize(16);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView meta = new TextView(requireContext());
        meta.setText(getString(R.string.lyric_work_meta, statusText(work.getStatus()), formatTime(work.getUpdatedAt())));
        meta.setTextSize(12);
        meta.setTextColor(0xFF666666);
        meta.setPadding(0, dp(4), 0, 0);

        TextView preview = new TextView(requireContext());
        preview.setText(work.getContent().isEmpty() ? getString(R.string.lyric_empty_content) : work.getContent());
        preview.setTextSize(14);
        preview.setPadding(0, dp(10), 0, 0);

        content.addView(title);
        content.addView(meta);
        content.addView(preview);

        LinearLayout actionRow = new LinearLayout(requireContext());
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setPadding(0, dp(10), 0, 0);

        MaterialButton editButton = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        editButton.setText(R.string.common_edit);
        editButton.setOnClickListener(v -> openWorkEditor(work));

        MaterialButton deleteButton = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        deleteParams.leftMargin = dp(8);
        deleteButton.setLayoutParams(deleteParams);
        deleteButton.setText(R.string.common_delete);
        deleteButton.setOnClickListener(v -> deleteWork(work));

        actionRow.addView(editButton);
        actionRow.addView(deleteButton);
        content.addView(actionRow);
        card.addView(content);
        return card;
    }

    private List<LyricWork> getFilteredWorks() {
        List<LyricWork> filtered = new ArrayList<>();
        String keyword = appliedKeyword;
        for (LyricWork work : works) {
            boolean statusMatch = "all".equals(selectedStatus) || selectedStatus.equals(work.getStatus());
            boolean keywordMatch = keyword.isEmpty()
                    || work.getTitle().toLowerCase(Locale.getDefault()).contains(keyword)
                    || work.getContent().toLowerCase(Locale.getDefault()).contains(keyword);
            if (statusMatch && keywordMatch) {
                filtered.add(work);
            }
        }
        return filtered;
    }

    private void persistWorks() {
        store.saveWorks(works);
    }

    private void reloadWorks() {
        works.clear();
        works.addAll(store.getWorks());
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadWorks();
        renderWorks();
    }

    private String statusText(String status) {
        if ("draft".equals(status)) {
            return getString(R.string.lyric_status_draft);
        }
        if ("editing".equals(status)) {
            return getString(R.string.lyric_status_editing);
        }
        return getString(R.string.lyric_status_finished);
    }

    private String formatTime(long time) {
        return new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date(time));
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
