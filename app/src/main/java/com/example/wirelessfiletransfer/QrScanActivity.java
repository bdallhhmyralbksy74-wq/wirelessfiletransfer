package com.example.wirelessfiletransfer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.journeyapps.barcodescanner.CaptureManager;
import com.journeyapps.barcodescanner.CompoundBarcodeView;

public class QrScanActivity extends AppCompatActivity {

    private CaptureManager capture;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scan);

        CompoundBarcodeView barcodeScannerView =
                findViewById(R.id.barcodeScannerView);

        Button btnManualInput =
                findViewById(R.id.btnManualInput);

        capture = new CaptureManager(
                this,
                barcodeScannerView
        );

        capture.initializeFromIntent(
                getIntent(),
                savedInstanceState
        );

        capture.decode();

        // =====================================================
        // 1. قراءة QR - المسار الحقيقي لاحقًا
        // =====================================================

        barcodeScannerView.decodeSingle(result -> {

            if (result != null && result.getText() != null) {
                processAndConnect(result.getText());
            }
        });

        // =====================================================
        // 2. زر إدخال البيانات يدويًا
        // =====================================================
        // مؤقتًا أثناء بناء الواجهات:
        // عند الضغط عليه ننتقل مباشرة إلى ConnectedActivity
        // حتى نستطيع متابعة اختبار تسلسل المشروع.

        btnManualInput.setOnClickListener(v -> {

            Intent intent = new Intent(
                    QrScanActivity.this,
                    ConnectedActivity.class
            );

            startActivity(intent);

        });
    }

    // =========================================================
    // الاتصال الحقيقي عبر QR
    // =========================================================

    private void processAndConnect(String qrResult) {

        try {

            String[] parts = qrResult.split(":");

            if (parts.length == 2) {

                String serverIp = parts[0];

                int serverPort =
                        Integer.parseInt(parts[1]);

                ClientConnectionManager.connectToServer(
                        serverIp,
                        serverPort,
                        new ClientConnectionManager.OnConnectListener() {

                            @Override
                            public void onConnected() {

                                runOnUiThread(() -> {

                                    Toast.makeText(
                                            QrScanActivity.this,
                                            "تم الاتصال بالكمبيوتر بنجاح!",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    // الانتقال إلى الواجهة التالية
                                    Intent intent =
                                            new Intent(
                                                    QrScanActivity.this,
                                                    ConnectedActivity.class
                                            );

                                    intent.putExtra(
                                            "SERVER_IP",
                                            serverIp
                                    );

                                    intent.putExtra(
                                            "SERVER_PORT",
                                            serverPort
                                    );

                                    startActivity(intent);

                                    finish();
                                });
                            }

                            @Override
                            public void onError(String error) {

                                runOnUiThread(() ->
                                        Toast.makeText(
                                                QrScanActivity.this,
                                                "فشل الاتصال: " + error,
                                                Toast.LENGTH_LONG
                                        ).show()
                                );
                            }
                        }
                );

            } else {

                Toast.makeText(
                        this,
                        "صيغة البيانات غير صالحة. استخدم IP:Port",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "خطأ في تحليل البيانات: "
                            + e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // =========================================================
    // دورة حياة قارئ QR
    // =========================================================

    @Override
    protected void onResume() {
        super.onResume();

        if (capture != null) {
            capture.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (capture != null) {
            capture.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (capture != null) {
            capture.onDestroy();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        if (capture != null) {
            capture.onSaveInstanceState(outState);
        }
    }
}