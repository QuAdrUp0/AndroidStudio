package com.example.mobdevdashboard;

import android.content.ActivityNotFoundException;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.DocumentItem;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/** Shows one profile document and a sample file picker. Nothing is actually uploaded. */
public class DocumentDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_INDEX = "document_index";

    private TextView fileName;
    private MaterialButton submit;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onFilePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_document_details);
        Ui.setupHeader(this, R.string.title_document);

        List<DocumentItem> documents = SampleData.getDocuments();
        int index = getIntent().getIntExtra(EXTRA_INDEX, 1);
        if (index < 0 || index >= documents.size()) index = 1;
        final int documentIndex = index;
        DocumentItem document = documents.get(index);
        boolean needsRevision = document.action == DocumentItem.ACTION_RESUBMIT;

        fileName = findViewById(R.id.tv_file_name);
        submit = findViewById(R.id.btn_resubmit);

        ((TextView) findViewById(R.id.tv_document_name)).setText(document.name);
        BadgeStyler.apply(findViewById(R.id.tv_document_status), document.statusLabel, document.statusVariant);
        findViewById(R.id.box_guidance).setVisibility(needsRevision ? View.VISIBLE : View.GONE);
        if (!needsRevision) {
            ((TextView) findViewById(R.id.tv_upload_title)).setText(R.string.upload_title_new);
            fileName.setText(R.string.upload_none_new);
            submit.setText(R.string.action_submit_document);
        }

        findViewById(R.id.btn_choose).setOnClickListener(v -> {
            try {
                picker.launch("*/*");
            } catch (ActivityNotFoundException e) {
                Ui.snack(this, getString(R.string.snack_no_picker));
            }
        });
        submit.setOnClickListener(v -> {
            submit.setEnabled(false);
            SampleData.markDocumentSubmitted(documentIndex);
            Ui.snackThenFinish(this, getString(R.string.snack_resubmitted));
        });
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }

    private void onFilePicked(Uri uri) {
        if (uri == null) return;
        fileName.setText(displayName(uri));
        submit.setEnabled(true);
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0 && cursor.getString(column) != null) return cursor.getString(column);
            }
        } catch (RuntimeException ignored) {
            // Fall through to a generic label.
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : getString(R.string.upload_selected_fallback);
    }
}
