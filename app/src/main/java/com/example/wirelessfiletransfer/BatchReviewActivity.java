package com.example.wirelessfiletransfer;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class BatchReviewActivity extends AppCompatActivity {

    private TextView tvTotalFilesCount, tvTotalSize;
    private ArrayList<Uri> selectedFileUris;
    private boolean isPrivateMode = false;
    private BatchFilesAdapter adapter;

    // متغيرات الاتصال بالطرف الآخر
    private String receiverIp;
    private int receiverPort;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_review);

        RecyclerView recyclerViewBatchFiles = findViewById(R.id.recyclerViewBatchFiles);
        Button btnSendBatch = findViewById(R.id.btnSendBatch);

        // إخفاء زر الاختبار المؤقت لم يعد هناك حاجة له
        Button btnTestAuth = findViewById(R.id.btnTestAuth);
        if (btnTestAuth != null) {
            btnTestAuth.setVisibility(View.GONE);
        }

        tvTotalFilesCount = findViewById(R.id.tvTotalFilesCount);
        tvTotalSize = findViewById(R.id.tvTotalSize);

        // استقبال البيانات الممررة عبر الـ Intent
        selectedFileUris = getIntent().getParcelableArrayListExtra("SELECTED_FILES");
        isPrivateMode = getIntent().getBooleanExtra("IS_PRIVATE_MODE", false);

        // استقبال الـ IP والـ Port الحقيقيين مع قيمة احتياطية
        receiverIp = getIntent().getStringExtra("RECEIVER_IP");
        receiverPort = getIntent().getIntExtra("RECEIVER_PORT", 8888);

        if (receiverIp == null || receiverIp.isEmpty()) {
            receiverIp = "192.168.1.5";
        }

        if (selectedFileUris == null) {
            selectedFileUris = new ArrayList<>();
        }

        // تحديث إحصائيات الملفات
        updateBatchStats();

        // تغيير نص الزر ديناميكياً بناءً على وضع الخصوصية
        if (isPrivateMode) {
            btnSendBatch.setText("إرسال طلب النقل");
        } else {
            btnSendBatch.setText("إرسال الملفات");
        }

        // إعداد RecyclerView
        recyclerViewBatchFiles.setLayoutManager(new LinearLayoutManager(this));

        // إعداد Adapter
        adapter = new BatchFilesAdapter(
                this,
                selectedFileUris,
                new BatchFilesAdapter.OnItemActionListener() {
                    @Override
                    public void onPreviewClick(Uri uri) {
                        previewFile(uri);
                    }

                    @Override
                    public void onRemoveClick(int position) {
                        removeFileAt(position);
                    }
                }
        );

        recyclerViewBatchFiles.setAdapter(adapter);

        // =====================================================
        // زر الإرسال الرئيسي (ديناميكي حسب الوضع: خاص أو عام)
        // =====================================================
        btnSendBatch.setOnClickListener(v -> {
            if (selectedFileUris.isEmpty()) {
                Toast.makeText(this, "لا توجد ملفات للإرسال", Toast.LENGTH_SHORT).show();
                return;
            }

            // =====================================================
            // 1. إذا كان الوضع "خاص (Private)" ◄ إرسال طلب النقل التمهيدي فقط
            // =====================================================
            if (isPrivateMode) {
                // إنشاء نافذة انتظار مؤقتة ريثما يرد الطرف الآخر بالموافقة أو الرفض
                AlertDialog progressDialog = new AlertDialog.Builder(this)
                        .setView(R.layout.dialog_transfer_progress)
                        .setCancelable(false)
                        .create();

                TextView tvFileName = progressDialog.findViewById(R.id.tvCurrentFileName);
                android.widget.ProgressBar progressBar = progressDialog.findViewById(R.id.progressBarTransfer);

                if (tvFileName != null) {
                    tvFileName.setText("جاري إرسال طلب النقل، بانتظار موافقة الطرف الآخر...");
                }
                if (progressBar != null) {
                    progressBar.setIndeterminate(true);
                }
                progressDialog.show();

                TransferManager.sendTransferRequest(
                        this,
                        receiverIp,
                        receiverPort,
                        selectedFileUris,
                        new TransferManager.OnAuthResponseListener() {
                            @Override
                            public void onAccepted(ArrayList<Uri> approvedFiles) {
                                runOnUiThread(() -> {
                                    progressDialog.dismiss();
                                    Toast.makeText(BatchReviewActivity.this, "تمت الموافقة! جاري نقل الملفات...", Toast.LENGTH_LONG).show();

                                    // الانتقال إلى شاشة تقدم النقل الاحترافية بالملفات المقبولة
                                    startProgressActivity(approvedFiles);
                                });
                            }

                            @Override
                            public void onRejected(String reason) {
                                runOnUiThread(() -> {
                                    progressDialog.dismiss();
                                    Toast.makeText(BatchReviewActivity.this, "تم رفض طلب النقل: " + reason, Toast.LENGTH_LONG).show();
                                });
                            }

                            @Override
                            public void onError(String error) {
                                runOnUiThread(() -> {
                                    progressDialog.dismiss();
                                    Toast.makeText(BatchReviewActivity.this, "خطأ في الاتصال: " + error, Toast.LENGTH_LONG).show();
                                });
                            }
                        }
                );
                return;
            }

            // =====================================================
            // 2. إذا كان الوضع "عام (Public)" ◄ الانتقال المباشر لشاشة التقدم الاحترافية
            // =====================================================
            startProgressActivity(selectedFileUris);
        });
    }

    // =========================================================
    // دالة مساعدة للانتقال إلى شاشة تقدم النقل (TransferProgressActivity)
    // =========================================================
    private void startProgressActivity(ArrayList<Uri> filesToSend) {
        Intent intent = new Intent(BatchReviewActivity.this, TransferProgressActivity.class);

        // تمرير الملفات والبيانات المطلوبة لشاشة التقدم
        intent.putParcelableArrayListExtra("FILES_TO_SEND", filesToSend);
        intent.putExtra("RECEIVER_IP", receiverIp);
        intent.putExtra("RECEIVER_PORT", receiverPort);

        startActivity(intent);
        finish();
    }

    // =========================================================
    // حذف ملف من الحزمة
    // =========================================================
    private void removeFileAt(int position) {
        if (position >= 0 && position < selectedFileUris.size()) {
            selectedFileUris.remove(position);
            adapter.notifyItemRemoved(position);
            updateBatchStats();
            Toast.makeText(this, "تم إزالة الملف من الحزمة", Toast.LENGTH_SHORT).show();

            if (selectedFileUris.isEmpty()) {
                finish();
            }
        }
    }

    // =========================================================
    // تحديث إحصائيات الملفات
    // =========================================================
    private void updateBatchStats() {
        int count = selectedFileUris.size();
        long totalBytes = 0;

        for (Uri uri : selectedFileUris) {
            totalBytes += getFileSize(this, uri);
        }

        tvTotalFilesCount.setText("إجمالي الملفات: " + count);
        tvTotalSize.setText("الحجم: " + formatSize(totalBytes));
    }

    // =========================================================
    // معاينة الملف
    // =========================================================
    private void previewFile(Uri fileUri) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            String mimeType = getContentResolver().getType(fileUri);
            if (mimeType == null) {
                mimeType = "*/*";
            }
            viewIntent.setDataAndType(fileUri, mimeType);
            viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(viewIntent);
        } catch (Exception e) {
            Toast.makeText(this, "عذراً، لا يوجد تطبيق يدعم معاينة هذا الملف", Toast.LENGTH_SHORT).show();
        }
    }

    // =========================================================
    // الحصول على حجم الملف
    // =========================================================
    private static long getFileSize(Context context, Uri uri) {
        long size = 0;
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIndex != -1) {
                    size = cursor.getLong(sizeIndex);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    // =========================================================
    // تنسيق حجم الملف
    // =========================================================
    private static String formatSize(long sizeBytes) {
        if (sizeBytes <= 0) {
            return "0 B";
        }
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(sizeBytes) / Math.log10(1024));
        return String.format("%.1f %s", sizeBytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}