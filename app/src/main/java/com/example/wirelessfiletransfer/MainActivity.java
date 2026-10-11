package com.example.wirelessfiletransfer;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    private Button btnStart;
    private Button btnHotspotSettings;
    private MainAnimView mainAnim;
    private TextView textStatus;
    private View dotStatus;
    private ObjectAnimator dotBlink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) getSupportActionBar().hide();
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#0F0A24"));
        window.setNavigationBarColor(Color.parseColor("#0F0A24"));
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(window, window.getDecorView());
        bars.setAppearanceLightStatusBars(false);
        bars.setAppearanceLightNavigationBars(false);

        btnStart = findViewById(R.id.buttonStart);
        btnHotspotSettings = findViewById(R.id.btnHotspotSettings);
        mainAnim = findViewById(R.id.mainAnim);
        textStatus = findViewById(R.id.textStatus);
        dotStatus = findViewById(R.id.dotStatus);

        dotBlink = ObjectAnimator.ofFloat(dotStatus, "alpha", 1f, 0.25f);
        dotBlink.setDuration(700);
        dotBlink.setRepeatCount(ValueAnimator.INFINITE);
        dotBlink.setRepeatMode(ValueAnimator.REVERSE);
        dotBlink.start();

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, QrScanActivity.class);
                startActivity(intent);
            }
        });

        btnHotspotSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this,
                            "تعذّر فتح الإعدادات", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dotBlink != null && !dotBlink.isStarted()) dotBlink.start();
    }

    @Override
    protected void onPause() {
        if (dotBlink != null) dotBlink.cancel();
        super.onPause();
    }

    public void setConnectionState(int state) {
        mainAnim.setState(state);
        switch (state) {
            case MainAnimView.STATE_CONNECTED:
                textStatus.setText("تم الاتصال");
                dotStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#22C55E")));
                dotBlink.cancel();
                dotStatus.setAlpha(1f);
                break;
            case MainAnimView.STATE_FAILED:
                textStatus.setText("تعذّر الاتصال");
                dotStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
                dotBlink.cancel();
                dotStatus.setAlpha(1f);
                break;
            default:
                textStatus.setText("بانتظار الكمبيوتر...");
                dotStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#22C55E")));
                if (!dotBlink.isStarted()) dotBlink.start();
                break;
        }
    }
}