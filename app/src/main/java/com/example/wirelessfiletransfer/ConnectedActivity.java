package com.example.wirelessfiletransfer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class ConnectedActivity extends AppCompatActivity {

    private Button btnPublic, btnPrivate;
    private MaterialButton btnContinue;
    private boolean isPrivateMode = false; // لتخزين الوضع المختار
    private boolean isModeSelected = false; // هل تم اختيار أحد الوضعين؟

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connected);

        btnPublic = findViewById(R.id.btnPublic);
        btnPrivate = findViewById(R.id.btnPrivate);
        btnContinue = findViewById(R.id.btnContinue);

        // جعل زر المتابعة معطلاً في البداية
        btnContinue.setEnabled(false);
        btnContinue.setAlpha(0.5f);

        // عند اختيار الوضع العام
        btnPublic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isPrivateMode = false;
                isModeSelected = true;

                // تمييز الزر المختار بلون بارز وإطفاء الآخر
                btnPublic.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_blue_dark));
                btnPublic.setTextColor(getResources().getColor(android.R.color.white));

                btnPrivate.setBackgroundTintList(getResources().getColorStateList(android.R.color.darker_gray));
                btnPrivate.setTextColor(getResources().getColor(android.R.color.black));

                // تفعيل زر المتابعة
                btnContinue.setEnabled(true);
                btnContinue.setAlpha(1.0f);

                Toast.makeText(ConnectedActivity.this, "تم اختيار: وضع عام (نقل مباشر)", Toast.LENGTH_SHORT).show();
            }
        });

        // عند اختيار الوضع الخاص
        btnPrivate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isPrivateMode = true;
                isModeSelected = true;

                // تمييز الزر المختار بلون بارز وإطفاء الآخر
                btnPrivate.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_green_dark));
                btnPrivate.setTextColor(getResources().getColor(android.R.color.white));

                btnPublic.setBackgroundTintList(getResources().getColorStateList(android.R.color.darker_gray));
                btnPublic.setTextColor(getResources().getColor(android.R.color.black));

                // تفعيل زر المتابعة
                btnContinue.setEnabled(true);
                btnContinue.setAlpha(1.0f);

                Toast.makeText(ConnectedActivity.this, "تم اختيار: وضع خاص (يتطلب موافقة المالك)", Toast.LENGTH_SHORT).show();
            }
        });

        // الانتقال إلى الشاشة الرابعة مع تمرير حالة الوضع المختار
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isModeSelected) {
                    Intent intent = new Intent(ConnectedActivity.this, FileExplorerActivity.class);
                    intent.putExtra("IS_PRIVATE_MODE", isPrivateMode);
                    startActivity(intent);
                }
            }
        });
    }
}
