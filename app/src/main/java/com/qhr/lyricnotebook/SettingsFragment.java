package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.qhr.lyricnotebook.data.LocalDataStore;

public class SettingsFragment extends Fragment {
    private LocalDataStore store;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        store = LocalDataStore.getInstance(requireContext());

        SwitchMaterial autoSave = root.findViewById(R.id.switch_auto_save);
        SwitchMaterial darkMode = root.findViewById(R.id.switch_dark_mode);
        MaterialButton exportButton = root.findViewById(R.id.btn_export_local);
        MaterialButton importButton = root.findViewById(R.id.btn_import_local);

        autoSave.setChecked(store.isAutoSaveEnabled());
        darkMode.setChecked(store.isDarkModeEnabled());

        autoSave.setOnCheckedChangeListener((buttonView, isChecked) -> store.setAutoSaveEnabled(isChecked));
        darkMode.setOnCheckedChangeListener((buttonView, isChecked) -> store.setDarkModeEnabled(isChecked));

        exportButton.setOnClickListener(v -> showExportDialog());
        importButton.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ImportDataActivity.class))
        );
        return root;
    }

    private void showExportDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.settings_export_dialog_title)
                .setMessage(store.exportJson())
                .setPositiveButton(R.string.common_ok, null)
                .show();
    }
}
