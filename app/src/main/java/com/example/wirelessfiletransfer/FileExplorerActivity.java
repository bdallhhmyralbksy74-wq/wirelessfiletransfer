package com.example.wirelessfiletransfer;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class FileExplorerActivity extends AppCompatActivity {

    private LinearLayout cardPhoneFiles;
    private LinearLayout cardComputerFiles;
    private Button btnDisconnect;
    private boolean isPrivateMode = false;

    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_explorer);

        cardPhoneFiles = findViewById(R.id.cardPhoneFiles);
        cardComputerFiles = findViewById(R.id.cardComputerFiles);
        btnDisconnect = findViewById(R.id.btnDisconnect);

        // استقبال وضع الخصوصية من الشاشة السابقة
        isPrivateMode = getIntent().getBooleanExtra("IS_PRIVATE_MODE", false);

        // منتقي الملفات مع دعم الاختيار المتعدد (Batch Selection)
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        List<Uri> selectedFileUris = new ArrayList<>();

                        // التحقق من اختيار عدة ملفات
                        if (data.getClipData() != null) {
                            int count = data.getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                Uri fileUri = data.getClipData().getItemAt(i).getUri();
                                if (fileUri != null) {
                                    selectedFileUris.add(fileUri);
                                }
                            }
                        }
                        // أو اختيار ملف واحد فقط
                        else if (data.getData() != null) {
                            Uri fileUri = data.getData();
                            selectedFileUris.add(fileUri);
                        }

                        // معالجة الملفات المختارة دفعة واحدة
                        if (!selectedFileUris.isEmpty()) {
                            handleSelectedFilesBatch(selectedFileUris);
                        }
                    }
                }
        );

        cardPhoneFiles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSystemFilePicker();
            }
        });

        cardComputerFiles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(FileExplorerActivity.this,
                        "سيتم عرض ملفات الكمبيوتر المتصل (قيد التطوير)",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnDisconnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void openSystemFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        // تفعيل ميزة اختيار أكثر من ملف في نفس الوقت
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);

        try {
            filePickerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح مدير الملفات", Toast.LENGTH_SHORT).show();
        }
    }

    // دالة معالجة قائمة الملفات المختارة (Batch)
    // دالة معالجة قائمة الملفات المختارة والانتقال لشاشة المراجعة
    private void handleSelectedFilesBatch(List<Uri> uris) {
        if (uris == null || uris.isEmpty()) {
            return;
        }

        // إنشاء Intent للانتقال إلى BatchReviewActivity
        Intent intent = new Intent(FileExplorerActivity.this, BatchReviewActivity.class);

        // تمرير قائمة الملفات المحددة (ArrayList من نوع Uri)
        intent.putParcelableArrayListExtra("SELECTED_FILES", new ArrayList<>(uris));

        // تمرير وضع الخصوصية (عام / خاص) ليتم التعامل معه لاحقاً
        intent.putExtra("IS_PRIVATE_MODE", isPrivateMode);

        // فتح شاشة المراجعة
        startActivity(intent);
    }

    // دالة معاينة أي ملف (صورة، فيديو، مستند...) باستخدام التطبيق الافتراضي في النظام
    private void previewFile(Uri fileUri) {
        Intent viewIntent = new Intent(Intent.ACTION_VIEW);

        // جلب نوع الملف تلقائياً (MimeType)
        String mimeType = getContentResolver().getType(fileUri);
        if (mimeType == null) {
            mimeType = "*/*";
        }

        viewIntent.setDataAndType(fileUri, mimeType);
        // منح صلاحية مؤقتة لقراءة الملف للتطبيق الخارجي العارض
        viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(viewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "عذراً، لا يوجد تطبيق في جهازك يدعم فتح هذا الملف", Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) result = result.substring(cut + 1);
            }
        }
        return result != null ? result : "unknown_file";
    }

    private long getFileSize(Uri uri) {
        long size = 0;
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    size = cursor.getLong(sizeIndex);
                }
            }
        }
        return size;
    }

    private String formatSize(long bytes) {
        if (bytes <= 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.1f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}