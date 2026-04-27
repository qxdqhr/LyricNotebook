package com.qhr.lyricnotebook.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.view.ContextThemeWrapper;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.qhr.lyricnotebook.R;
import com.qhr.lyricnotebook.model.Tag;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class TagSelectorView extends HorizontalScrollView {
    public interface OnSelectionChangedListener {
        void onSelectionChanged(@NonNull Set<Long> selectedTagIds);
    }

    private final ChipGroup chipGroup;
    private final List<Tag> tags = new ArrayList<>();
    private final List<Integer> dynamicTagChipIds = new ArrayList<>();
    private final Set<Long> selectedTagIds = new LinkedHashSet<>();
    private boolean includeAllOption = false;
    private boolean singleSelection = true;
    private int chipStyleResId = 0;
    private int allChipId = View.NO_ID;
    @Nullable
    private OnSelectionChangedListener onSelectionChangedListener;

    public TagSelectorView(@NonNull Context context) {
        this(context, null);
    }

    public TagSelectorView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TagSelectorView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setHorizontalScrollBarEnabled(false);
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        chipGroup = new ChipGroup(context);
        chipGroup.setSingleLine(false);
        container.addView(chipGroup, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        addView(container, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        applyAttributes(context, attrs, defStyleAttr);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> syncSelectionFromChips());
    }

    public void setConfig(boolean singleSelection, boolean includeAllOption) {
        this.singleSelection = singleSelection;
        this.includeAllOption = includeAllOption;
        chipGroup.setSingleSelection(singleSelection);
        renderChips();
    }

    public void setTags(@Nullable List<Tag> newTags) {
        tags.clear();
        if (newTags != null) {
            tags.addAll(newTags);
        }
        selectedTagIds.retainAll(extractTagIds(tags));
        renderChips();
    }

    public void setSelectedTagIds(@Nullable List<Long> ids) {
        selectedTagIds.clear();
        if (ids != null) {
            selectedTagIds.addAll(ids);
        }
        syncChipsFromSelection();
    }

    @NonNull
    public List<Long> getSelectedTagIds() {
        return new ArrayList<>(selectedTagIds);
    }

    public void setOnSelectionChangedListener(@Nullable OnSelectionChangedListener listener) {
        onSelectionChangedListener = listener;
    }

    private void renderChips() {
        chipGroup.removeAllViews();
        dynamicTagChipIds.clear();
        allChipId = View.NO_ID;

        if (includeAllOption) {
            Chip allChip = createChip(getContext().getString(R.string.common_all));
            allChipId = View.generateViewId();
            allChip.setId(allChipId);
            allChip.setChecked(selectedTagIds.isEmpty());
            chipGroup.addView(allChip);
        }

        for (Tag tag : tags) {
            Chip chip = createChip(tag.getName());
            int chipId = View.generateViewId();
            chip.setId(chipId);
            chip.setChecked(selectedTagIds.contains(tag.getId()));
            chipGroup.addView(chip);
            dynamicTagChipIds.add(chipId);
        }

        if (singleSelection && includeAllOption && selectedTagIds.isEmpty() && allChipId != View.NO_ID) {
            chipGroup.check(allChipId);
        }
    }

    private Chip createChip(String text) {
        Chip chip;
        if (chipStyleResId != 0) {
            chip = new Chip(new ContextThemeWrapper(getContext(), chipStyleResId), null);
        } else {
            chip = new Chip(getContext());
        }
        chip.setText(text);
        chip.setCheckable(true);
        chip.setClickable(true);
        return chip;
    }

    private void applyAttributes(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        TypedArray typedArray = context.obtainStyledAttributes(
                attrs,
                R.styleable.TagSelectorView,
                defStyleAttr,
                0
        );
        singleSelection = typedArray.getBoolean(R.styleable.TagSelectorView_tsv_singleSelection, singleSelection);
        includeAllOption = typedArray.getBoolean(R.styleable.TagSelectorView_tsv_includeAllOption, includeAllOption);
        chipStyleResId = typedArray.getResourceId(R.styleable.TagSelectorView_tsv_chipStyle, 0);
        int horizontalSpacing = typedArray.getDimensionPixelSize(
                R.styleable.TagSelectorView_tsv_chipSpacingHorizontal,
                chipGroup.getChipSpacingHorizontal()
        );
        int verticalSpacing = typedArray.getDimensionPixelSize(
                R.styleable.TagSelectorView_tsv_chipSpacingVertical,
                chipGroup.getChipSpacingVertical()
        );
        boolean singleLine = typedArray.getBoolean(R.styleable.TagSelectorView_tsv_chipSingleLine, false);
        typedArray.recycle();

        chipGroup.setSingleSelection(singleSelection);
        chipGroup.setSingleLine(singleLine);
        chipGroup.setChipSpacingHorizontal(horizontalSpacing);
        chipGroup.setChipSpacingVertical(verticalSpacing);
    }

    private void syncSelectionFromChips() {
        selectedTagIds.clear();
        if (singleSelection) {
            int checkedId = chipGroup.getCheckedChipId();
            if (checkedId == View.NO_ID || checkedId == allChipId) {
                notifySelectionChanged();
                return;
            }
            int index = dynamicTagChipIds.indexOf(checkedId);
            if (index >= 0 && index < tags.size()) {
                selectedTagIds.add(tags.get(index).getId());
            }
            notifySelectionChanged();
            return;
        }

        List<Integer> checkedIds = chipGroup.getCheckedChipIds();
        for (int checkedId : checkedIds) {
            int index = dynamicTagChipIds.indexOf(checkedId);
            if (index >= 0 && index < tags.size()) {
                selectedTagIds.add(tags.get(index).getId());
            }
        }
        notifySelectionChanged();
    }

    private void syncChipsFromSelection() {
        for (int i = 0; i < dynamicTagChipIds.size() && i < tags.size(); i++) {
            Chip chip = chipGroup.findViewById(dynamicTagChipIds.get(i));
            if (chip != null) {
                chip.setChecked(selectedTagIds.contains(tags.get(i).getId()));
            }
        }
        if (includeAllOption && allChipId != View.NO_ID && singleSelection) {
            Chip allChip = chipGroup.findViewById(allChipId);
            if (allChip != null) {
                allChip.setChecked(selectedTagIds.isEmpty());
            }
        }
        notifySelectionChanged();
    }

    private void notifySelectionChanged() {
        if (onSelectionChangedListener != null) {
            onSelectionChangedListener.onSelectionChanged(new LinkedHashSet<>(selectedTagIds));
        }
    }

    @NonNull
    private Set<Long> extractTagIds(@NonNull List<Tag> source) {
        Set<Long> ids = new LinkedHashSet<>();
        for (Tag tag : source) {
            ids.add(tag.getId());
        }
        return ids;
    }
}
