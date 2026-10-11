package com.example.wirelessfiletransfer; // غيّره إلى اسم الـ package الخاص بمشروعك

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_MS = 3000; // مدة العرض بالملي ثانية

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goNext = this::openMain;
    private boolean launched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // الانتقال التلقائي بعد المدة المحددة
        handler.postDelayed(goNext, SPLASH_MS);

        // لمسة على الشاشة = تخطي فوري (احذف السطر التالي إن لم تردها)
        findViewById(R.id.splashRoot).setOnClickListener(v -> openMain());
    }

    private void openMain() {
        if (launched) return; // يمنع الفتح مرتين
        launched = true;
        handler.removeCallbacks(goNext);

        // استبدل MainActivity باسم واجهتك الرئيسية الفعلية
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish(); // لا يعود المستخدم لشاشة البداية بزر الرجوع
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(goNext);
        super.onDestroy();
    }
}