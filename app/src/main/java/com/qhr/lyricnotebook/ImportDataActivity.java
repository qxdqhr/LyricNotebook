package com.qhr.lyricnotebook;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.qhr.lyricnotebook.data.LocalDataStore;

public class ImportDataActivity extends AppCompatActivity {
    private LocalDataStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_import_data);
        setTitle(R.string.settings_import_dialog_title);
        store = LocalDataStore.getInstance(this);

        EditText etJson = findViewById(R.id.et_import_page_json);
        MaterialButton btnImport = findViewById(R.id.btn_import_page_submit);
        btnImport.setOnClickListener(v -> {
            String payload = etJson.getText() == null ? "" : etJson.getText().toString().trim();
            if (payload.isEmpty()) {
                Toast.makeText(this, R.string.settings_import_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            int code = store.importJson(payload);
            int messageRes;
            if (code == LocalDataStore.IMPORT_OK) {
                messageRes = R.string.settings_import_success;
            } else if (code == LocalDataStore.IMPORT_VERSION_UNSUPPORTED) {
                messageRes = R.string.settings_import_version_unsupported;
            } else {
                messageRes = R.string.settings_import_invalid;
            }
            Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
            if (code == LocalDataStore.IMPORT_OK) {
                finish();
            }
        });
    }
}
