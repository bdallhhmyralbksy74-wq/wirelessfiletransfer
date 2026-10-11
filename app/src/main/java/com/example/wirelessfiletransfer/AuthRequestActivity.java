package com.example.wirelessfiletransfer;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AuthRequestActivity extends AppCompatActivity {

    private ArrayList<Uri> incomingFileUris;
    private AuthFilesAdapter adapter;
    private TextView tvFileCount, tvTotalSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_auth_request);

            RecyclerView recyclerViewAuthFiles = findViewById(R.id.recyclerViewAuthFiles);
            MaterialButton btnRejectAll = findViewById(R.id.btnRejectAll);
            MaterialButton btnAllowSelected = findViewById(R.id.btnAllowSelected);
            tvFileCount = findViewById(R.id.tvFileCount);
            tvTotalSize = findViewById(R.id.tvTotalSize);

            incomingFileUris = getIntent().getParcelableArrayListExtra("INCOMING_FILES");
            if (incomingFileUris == null || incomingFileUris.isEmpty()) {
                incomingFileUris = new ArrayList<>();
                incomingFileUris.add(Uri.parse("content://media/external/downloads/Document.pdf"));
                incomingFileUris.add(Uri.parse("content://media/external/downloads/Image.png"));
            }

            updateSummaryStats();

            if (recyclerViewAuthFiles != null) {
                recyclerViewAuthFiles.setLayoutManager(new LinearLayoutManager(this));
                adapter = new AuthFilesAdapter(this, incomingFileUris, uri -> previewFile(uri));
                recyclerViewAuthFiles.setAdapter(adapter);
            }

            if (btnRejectAll != null) {
                btnRejectAll.setOnClickListener(v -> {
                    Toast.makeText(this, "تم رفض طلب النقل", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            if (btnAllowSelected != null) {
                btnAllowSelected.setOnClickListener(v -> {
                    ArrayList<Uri> approvedFiles = new ArrayList<>();
                    if (adapter != null) {
                        HashMap<Uri, Boolean> selectionMap = adapter.getSelectionMap();
                        for (Map.Entry<Uri, Boolean> entry : selectionMap.entrySet()) {
                            if (entry.getValue()) {
                                approvedFiles.add(entry.getKey());
                            }
                        }
                    }

                    if (approvedFiles.isEmpty()) {
                        Toast.makeText(this, "لم يتم تحديد أي ملف للموافقة", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Toast.makeText(this,
                            "تمت الموافقة على " + approvedFiles.size() + " ملف/ملفات",
                            Toast.LENGTH_SHORT).show();

                    // هنا لاحقاً: إرسال transfer_accepted عبر WebSocket مع approvedFiles
                    finish();
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "حدث خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void updateSummaryStats() {
        if (incomingFileUris == null) return;
        int count = incomingFileUris.size();
        long totalBytes = 0;
        for (Uri uri : incomingFileUris) {
            totalBytes += getFileSize(this, uri);
        }
        if (tvFileCount != null) tvFileCount.setText("إجمالي الملفات المختارة: " + count);
        if (tvTotalSize != null) tvTotalSize.setText("الحجم الإجمالي: " + formatSize(totalBytes));
    }

    private void previewFile(Uri fileUri) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            String mimeType = getContentResolver().getType(fileUri);
            if (mimeType == null) mimeType = "*/*";
            viewIntent.setDataAndType(fileUri, mimeType);
            viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(viewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "لا يوجد تطبيق لمعاينة هذا الملف", Toast.LENGTH_SHORT).show();
        }
    }

    private long getFileSize(Context context, Uri uri) {
        long size = 0;
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE);
                if (index != -1) size = cursor.getLong(index);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    private String formatSize(long sizeBytes) {
        if (sizeBytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(sizeBytes) / Math.log10(1024));
        return String.format("%.1f %s", sizeBytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}