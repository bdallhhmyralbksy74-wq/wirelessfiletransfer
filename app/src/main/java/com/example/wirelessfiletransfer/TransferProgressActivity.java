package com.example.wirelessfiletransfer;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TransferProgressActivity extends AppCompatActivity {

    private ProgressBar circularProgressBar;
    private TextView tvGlobalPercent, tvGlobalStatus, tvTimeRemaining, tvTransferSpeed;
    private ArrayList<Uri> fileUrisList;
    private ArrayList<String> fileNamesList;
    private TransferProgressAdapter adapter;

    // متغيرات الاتصال
    private String receiverIp;
    private int receiverPort;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_progress);

        // ربط العناصر مع الواجهة
        circularProgressBar = findViewById(R.id.circularProgressBar);
        tvGlobalPercent = findViewById(R.id.tvGlobalPercent);
        tvGlobalStatus = findViewById(R.id.tvGlobalStatus);
        tvTimeRemaining = findViewById(R.id.tvTimeRemaining);
        tvTransferSpeed = findViewById(R.id.tvTransferSpeed);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewProgressFiles);

        // استقبال البيانات الممررة عبر الـ Intent
        fileUrisList = getIntent().getParcelableArrayListExtra("FILES_TO_SEND");
        receiverIp = getIntent().getStringExtra("RECEIVER_IP");
        receiverPort = getIntent().getIntExtra("RECEIVER_PORT", 8888);

        if (fileUrisList == null) {
            fileUrisList = new ArrayList<>();
        }

        // استخراج أسماء الملفات لعرضها في القائمة
        fileNamesList = new ArrayList<>();
        for (Uri uri : fileUrisList) {
            fileNamesList.add(uri.getLastPathSegment() != null ? uri.getLastPathSegment() : "ملف غير معروف");
        }

        // إعداد الـ RecyclerView والـ Adapter
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransferProgressAdapter(fileNamesList);
        recyclerView.setAdapter(adapter);

        // بدء عملية النقل الفعلية عبر شبكة الواي فاي
        startActualFileTransfer();
    }

    // =========================================================
    // دالة بدء النقل الفعلي باستخدام TransferManager
    // =========================================================
    private void startActualFileTransfer() {
        if (fileUrisList.isEmpty()) {
            Toast.makeText(this, "لا توجد ملفات لنقلها", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvGlobalStatus.setText("جاري الاتصال بالطرف الآخر...");

        TransferManager.sendBatchFiles(
                this,
                receiverIp,
                receiverPort,
                fileUrisList,
                new TransferManager.OnTransferListener() {
                    @Override
                    public void onProgress(int fileIndex, String fileName, int progressPercent) {
                        runOnUiThread(() -> {
                            // تحديث الحالة العامة لكل ملف يتم إرساله
                            tvGlobalStatus.setText("جاري إرسال: " + fileName + " (" + (fileIndex + 1) + "/" + fileUrisList.size() + ")");
                            circularProgressBar.setProgress(progressPercent);
                            tvGlobalPercent.setText(progressPercent + "%");
                            tvTransferSpeed.setText("مستقر عبر السوكت");
                            tvTimeRemaining.setText("ملف رقم " + (fileIndex + 1));
                        });
                    }

                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            circularProgressBar.setProgress(100);
                            tvGlobalPercent.setText("100%");
                            tvGlobalStatus.setText("تم إرسال جميع الملفات بنجاح! 🚀");
                            Toast.makeText(TransferProgressActivity.this, "تم إرسال الملفات بنجاح", Toast.LENGTH_LONG).show();

                            // إنهاء النشاط بعد نجاح العملية بثوانٍ قليلة أو العودة
                            // finish();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            tvGlobalStatus.setText("فشل النقل!");
                            Toast.makeText(TransferProgressActivity.this, "خطأ في الإرسال: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }
}