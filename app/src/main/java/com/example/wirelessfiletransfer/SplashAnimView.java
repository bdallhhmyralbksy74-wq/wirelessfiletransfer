package com.example.wirelessfiletransfer; // غيّره إلى اسم الـ package الخاص بمشروعك

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class SplashAnimView extends View {

    // مساحة التصميم الأصلية؛ يتم تكبيرها تلقائياً لتناسب أي شاشة
    private static final float W = 380f, H = 320f;
    private static final float TWO_PI = (float) (Math.PI * 2);

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tmp = new Path();
    private final Path folderBack = new Path();
    private final RectF r = new RectF();

    private ValueAnimator clock;
    private float t = 0f; // الزمن بالثواني، يقود كل الحركات

    public SplashAnimView(Context c) { super(c); init(); }
    public SplashAnimView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        folderBack.moveTo(-10, -7);
        folderBack.lineTo(-3, -7);
        folderBack.lineTo(0, -4);
        folderBack.lineTo(10, -4);
        folderBack.lineTo(10, 10);
        folderBack.lineTo(-10, 10);
        folderBack.close();
    }

    public void start() {
        if (clock != null) return;
        clock = ValueAnimator.ofFloat(0f, 60f);
        clock.setDuration(60000);
        clock.setInterpolator(new LinearInterpolator());
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.addUpdateListener(a -> {
            t = (float) a.getAnimatedValue();
            invalidate();
        });
        clock.start();
    }

    public void stop() {
        if (clock != null) {
            clock.cancel();
            clock = null;
        }
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); start(); }
    @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }

    @Override protected void onDraw(Canvas c) {
        c.drawColor(0xFF0F0A24);
        float s = Math.min(getWidth() / W, getHeight() / H);
        c.save();
        // رفع الرسم قليلاً لترك مساحة للعنوان أسفل الشاشة
        c.translate((getWidth() - W * s) / 2f,
                (getHeight() - H * s) / 2f - getHeight() * 0.08f);
        c.scale(s, s);

        drawRings(c);
        drawArrows(c);
        drawCenterFolder(c);
        drawPhone(c);
        drawLaptop(c);
        for (int i = 0; i < 4; i++) drawOrbitIcon(c, i);
        sparkle(c, 120, 44, 4, 0x22C55E, 2.4f, 0f);
        sparkle(c, 260, 276, 4, 0xC4B5FD, 2f, 0.6f);
        sparkle(c, 318, 70, 3, 0xC4B5FD, 1.8f, 1f);
        sparkle(c, 70, 270, 3, 0x22C55E, 2.2f, 0.3f);

        c.restore();
    }

    private float pulse(float period, float delay) {
        return 0.5f - 0.5f * (float) Math.cos(TWO_PI * (t - delay) / period);
    }

    private void fill(int rgb, int alpha) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF000000 | rgb);
        p.setAlpha(alpha);
    }

    // حلقتا المدار: بنفسجية وخضراء بنقاط متدفقة باتجاهين متعاكسين
    private void drawRings(Canvas c) {
        float phase = (t % 3f) / 3f * 64f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.BUTT);

        p.setStrokeWidth(2.5f);
        p.setColor(0xCC7C3AED);
        p.setPathEffect(new DashPathEffect(new float[]{6, 10}, 64f - phase));
        r.set(50, 75, 330, 265);
        c.drawOval(r, p);

        p.setStrokeWidth(2f);
        p.setColor(0xB322C55E);
        p.setPathEffect(new DashPathEffect(new float[]{4, 12}, phase));
        r.set(68, 92, 312, 248);
        c.drawOval(r, p);

        p.setPathEffect(null);
    }

    // السهمان الدائريان في المنتصف: بنفسجي يدور باتجاه وأخضر باتجاه معاكس
    private void drawArrows(Canvas c) {
        float a = 360f * ((t % 6f) / 6f);
        p.setStrokeWidth(8f);
        p.setStrokeCap(Paint.Cap.ROUND);

        c.save();
        c.rotate(a, 190, 170);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(0xFFC026D3);
        r.set(148, 128, 232, 212);
        c.drawArc(r, 180, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        tmp.reset();
        tmp.moveTo(222, 165);
        tmp.lineTo(242, 165);
        tmp.lineTo(232, 183);
        tmp.close();
        c.drawPath(tmp, p);
        c.restore();

        c.save();
        c.rotate(-a, 190, 170);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(0xFF22C55E);
        c.drawArc(r, 0, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        tmp.reset();
        tmp.moveTo(138, 175);
        tmp.lineTo(158, 175);
        tmp.lineTo(148, 157);
        tmp.close();
        c.drawPath(tmp, p);
        c.restore();

        p.setStrokeCap(Paint.Cap.BUTT);
    }

    private void drawFolder(Canvas c, float cx, float cy, float scale, boolean front) {
        c.save();
        c.translate(cx, cy);
        c.scale(scale, scale);
        fill(0xC4B5FD, 255);
        c.drawPath(folderBack, p);
        if (front) {
            fill(0xA78BFA, 255);
            c.drawRect(-10, -2, 10, 7, p);
        }
        c.restore();
    }

    private void drawCenterFolder(Canvas c) {
        float s = 2f * (1f + 0.12f * pulse(2f, 0f)); // نبض خفيف
        drawFolder(c, 190, 170, s, true);
    }

    private void drawPhone(Canvas c) {
        c.save();
        c.rotate(-8, 60, 170);
        r.set(34, 120, 86, 220);
        fill(0x1E1450, 255);
        c.drawRoundRect(r, 10, 10, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xFFA78BFA);
        c.drawRoundRect(r, 10, 10, p);
        drawFolder(c, 60, 160, 1.3f, false);
        // ثلاث نقاط تومض كأن الملفات قيد الاستقبال
        for (int i = 0; i < 3; i++) {
            float al = 0.2f + 0.8f * pulse(1.2f, 0.2f * i);
            fill(0xC4B5FD, (int) (255 * al));
            c.drawCircle(52 + 8 * i, 192, 2.5f, p);
        }
        p.setAlpha(255);
        c.restore();
    }

    private void drawLaptop(Canvas c) {
        r.set(272, 120, 348, 172);
        fill(0x1E1450, 255);
        c.drawRoundRect(r, 4, 4, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xFFA78BFA);
        c.drawRoundRect(r, 4, 4, p);

        tmp.reset();
        tmp.moveTo(262, 172);
        tmp.lineTo(358, 172);
        tmp.lineTo(350, 185);
        tmp.lineTo(270, 185);
        tmp.close();
        fill(0x4C3A9E, 255);
        c.drawPath(tmp, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1f);
        p.setColor(0xFFA78BFA);
        c.drawPath(tmp, p);

        drawFolder(c, 310, 146, 1.5f, false);
    }

    // يظهر الملف عند خروجه من جهاز ويتلاشى عند دخوله الجهاز الآخر
    private float orbitAlpha(float f) {
        if (f < 0.12f) return f / 0.12f;
        if (f < 0.38f) return 1f;
        if (f < 0.50f) return (0.50f - f) / 0.12f;
        if (f < 0.62f) return (f - 0.50f) / 0.12f;
        if (f < 0.88f) return 1f;
        return (1f - f) / 0.12f;
    }

    private void drawOrbitIcon(Canvas c, int i) {
        // النصف العلوي: هاتف ← كمبيوتر، النصف السفلي: كمبيوتر ← هاتف
        float f = ((t + 2.5f * i) / 10f) % 1f;
        float alpha = orbitAlpha(f);
        if (alpha <= 0.01f) return;
        int a = (int) (255 * alpha);

        float th = (float) (Math.PI - 2 * Math.PI * f);
        float x = 190 + 140 * (float) Math.cos(th);
        float y = 170 - 95 * (float) Math.sin(th);
        float rot = -10f * (float) Math.cos(TWO_PI * (t + 0.5f * i) / 2f);

        c.save();
        c.translate(x, y);
        c.rotate(rot);

        switch (i % 4) {
            case 0: // مستند
                fill(0xA855F7, a);
                c.drawRoundRect(-14, -14, 14, 14, 7, 7, p);
                fill(0xF3E8FF, a);
                c.drawRect(-7, -6, 7, -3.5f, p);
                c.drawRect(-7, -1, 7, 1.5f, p);
                c.drawRect(-7, 4, 2, 6.5f, p);
                break;
            case 1: // صورة
                fill(0x8B5CF6, a);
                c.drawRoundRect(-14, -14, 14, 14, 7, 7, p);
                fill(0xF3E8FF, a);
                tmp.reset();
                tmp.moveTo(-9, 8);
                tmp.lineTo(-2, -3);
                tmp.lineTo(3, 3);
                tmp.lineTo(6, -1);
                tmp.lineTo(10, 8);
                tmp.close();
                c.drawPath(tmp, p);
                c.drawCircle(5, -6, 2.5f, p);
                break;
            case 2: // موسيقى
                fill(0xA855F7, a);
                c.drawRoundRect(-14, -14, 14, 14, 7, 7, p);
                fill(0xF3E8FF, a);
                c.drawCircle(-3, 6, 3.5f, p);
                c.drawRect(-0.5f, -8, 2, 6, p);
                c.drawRect(0, -8, 8, -5, p);
                break;
            default: // مجلد
                fill(0x22C55E, a);
                c.drawRoundRect(-14, -14, 14, 14, 7, 7, p);
                fill(0xDCFCE7, a);
                tmp.reset();
                tmp.moveTo(-9, -6);
                tmp.lineTo(-2, -6);
                tmp.lineTo(1, -3);
                tmp.lineTo(9, -3);
                tmp.lineTo(9, 8);
                tmp.lineTo(-9, 8);
                tmp.close();
                c.drawPath(tmp, p);
                break;
        }
        c.restore();
        p.setAlpha(255);
    }

    private void sparkle(Canvas c, float x, float y, float size, int rgb, float dur, float begin) {
        float al = pulse(dur, begin);
        fill(rgb, (int) (255 * al));
        c.drawRect(x, y, x + size, y + size, p);
        p.setAlpha(255);
    }
}