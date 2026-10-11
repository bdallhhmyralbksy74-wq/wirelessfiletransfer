package com.example.wirelessfiletransfer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * الرسم المتحرك للواجهة الرئيسية: أصغر وأهدأ من شاشة البداية، ويتغير حسب حالة الاتصال.
 * الاستخدام: animView.setState(MainAnimView.STATE_CONNECTED);
 */
public class MainAnimView extends View {

    public static final int STATE_WAITING = 0;   // بانتظار الكمبيوتر
    public static final int STATE_CONNECTED = 1; // تم الاتصال
    public static final int STATE_FAILED = 2;    // فشل الاتصال

    private static final float W = 360f, H = 240f;
    private static final float CX = 180f, CY = 120f;
    private static final float TWO_PI = (float) (Math.PI * 2);

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tmp = new Path();
    private final Path folderBack = new Path();
    private final RectF r = new RectF();

    private int state = STATE_WAITING;
    private boolean running = true;
    private long lastNanos = 0;

    private float clockT = 0f;      // ساعة عامة (ثوانٍ)
    private float stateT = 0f;      // الزمن منذ آخر تغيير للحالة
    private float orbitPhase = 0f;  // موضع الملفات على المدار (0..1)
    private float arrowAngle = 0f;  // زاوية دوران السهمين
    private float dashPhase = 0f;   // حركة النقاط على الحلقتين

    public MainAnimView(Context c) { super(c); init(); }
    public MainAnimView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        folderBack.moveTo(-10, -7);
        folderBack.lineTo(-3, -7);
        folderBack.lineTo(0, -4);
        folderBack.lineTo(10, -4);
        folderBack.lineTo(10, 10);
        folderBack.lineTo(-10, 10);
        folderBack.close();
    }

    public void setState(int newState) {
        if (newState == state) return;
        state = newState;
        stateT = 0f;
        invalidate();
    }

    public int getState() { return state; }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        lastNanos = 0;
        invalidate();
    }

    @Override protected void onDetachedFromWindow() {
        running = false;
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        running = (visibility == VISIBLE);
        lastNanos = 0;
        if (running) invalidate();
    }

    private void advance(float dt) {
        clockT += dt;
        stateT += dt;
        float orbitSpeed, arrowSpeed, dashSpeed;
        switch (state) {
            case STATE_CONNECTED: orbitSpeed = 1f / 4f; arrowSpeed = 90f; dashSpeed = 32f; break;
            case STATE_FAILED:    orbitSpeed = 0f;      arrowSpeed = 0f;  dashSpeed = 0f;  break;
            default:              orbitSpeed = 1f / 8f; arrowSpeed = 60f; dashSpeed = 21f; break;
        }
        orbitPhase = (orbitPhase + dt * orbitSpeed) % 1f;
        arrowAngle = (arrowAngle + dt * arrowSpeed) % 360f;
        dashPhase = (dashPhase + dt * dashSpeed) % 64f;
    }

    @Override protected void onDraw(Canvas c) {
        long now = System.nanoTime();
        float dt = (lastNanos == 0) ? 0f : Math.min((now - lastNanos) / 1e9f, 0.1f);
        lastNanos = now;
        advance(dt);

        float s = Math.min(getWidth() / W, getHeight() / H);
        c.save();
        c.translate((getWidth() - W * s) / 2f, (getHeight() - H * s) / 2f);
        c.scale(s, s);

        drawRings(c);
        drawArrows(c);
        drawCenter(c);
        drawPhone(c);
        drawLaptop(c);
        if (state != STATE_FAILED) {
            for (int i = 0; i < 2; i++) drawOrbitIcon(c, i);
        }

        c.restore();
        if (running) postInvalidateOnAnimation();
    }

    private float pulse(float period, float delay) {
        return 0.5f - 0.5f * (float) Math.cos(TWO_PI * (clockT - delay) / period);
    }

    private void fill(int rgb, int alpha) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF000000 | rgb);
        p.setAlpha(alpha);
    }

    private float easeOutBack(float x) {
        float c1 = 1.70158f, c3 = c1 + 1f;
        float v = x - 1f;
        return 1f + c3 * v * v * v + c1 * v * v;
    }

    // لون الحلقتين يتغير حسب الحالة: بنفسجي/أخضر، أخضر، أحمر
    private void drawRings(Canvas c) {
        int ring1, ring2;
        switch (state) {
            case STATE_CONNECTED: ring1 = 0xCC22C55E; ring2 = 0xB322C55E; break;
            case STATE_FAILED:    ring1 = 0xCCEF4444; ring2 = 0x80EF4444; break;
            default:              ring1 = 0xCC7C3AED; ring2 = 0xB322C55E; break;
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.BUTT);

        p.setStrokeWidth(2f);
        p.setColor(ring1);
        p.setPathEffect(new DashPathEffect(new float[]{6, 10}, 64f - dashPhase));
        r.set(68, 58, 292, 182);
        c.drawOval(r, p);

        p.setStrokeWidth(1.5f);
        p.setColor(ring2);
        p.setPathEffect(new DashPathEffect(new float[]{4, 12}, dashPhase));
        r.set(82, 70, 278, 170);
        c.drawOval(r, p);

        p.setPathEffect(null);
    }

    private void drawArrows(Canvas c) {
        boolean dim = (state == STATE_FAILED);
        p.setStrokeWidth(6f);
        p.setStrokeCap(Paint.Cap.ROUND);

        c.save();
        c.rotate(arrowAngle, CX, CY);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(dim ? 0x60C026D3 : 0xFFC026D3);
        r.set(152, 92, 208, 148);
        c.drawArc(r, 180, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        tmp.reset();
        tmp.moveTo(201, 116);
        tmp.lineTo(215, 116);
        tmp.lineTo(208, 128);
        tmp.close();
        c.drawPath(tmp, p);
        c.restore();

        c.save();
        c.rotate(-arrowAngle, CX, CY);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(dim ? 0x6022C55E : 0xFF22C55E);
        c.drawArc(r, 0, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        tmp.reset();
        tmp.moveTo(145, 124);
        tmp.lineTo(159, 124);
        tmp.lineTo(152, 112);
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

    // المنتصف: مجلد ينبض أثناء الانتظار، علامة صح عند النجاح، علامة × عند الفشل
    private void drawCenter(Canvas c) {
        if (state == STATE_WAITING) {
            drawFolder(c, CX, CY, 1.1f * (1f + 0.1f * pulse(2f, 0f)), true);
            return;
        }
        float k = easeOutBack(Math.min(stateT / 0.5f, 1f));
        c.save();
        c.translate(CX, CY);
        c.scale(k, k);
        boolean ok = (state == STATE_CONNECTED);
        fill(ok ? 0x22C55E : 0xEF4444, 255);
        c.drawCircle(0, 0, 18, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(0xFFFFFFFF);
        if (ok) {
            tmp.reset();
            tmp.moveTo(-8, 0);
            tmp.lineTo(-2, 6);
            tmp.lineTo(9, -6);
            c.drawPath(tmp, p);
        } else {
            c.drawLine(-6, -6, 6, 6, p);
            c.drawLine(6, -6, -6, 6, p);
        }
        p.setStrokeCap(Paint.Cap.BUTT);
        c.restore();
    }

    private void drawPhone(Canvas c) {
        c.save();
        c.rotate(-8, 62, 115);
        r.set(44, 80, 80, 150);
        fill(0x1E1450, 255);
        c.drawRoundRect(r, 8, 8, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xFFA78BFA);
        c.drawRoundRect(r, 8, 8, p);
        drawFolder(c, 62, 112, 0.9f, false);
        if (state == STATE_WAITING) {
            for (int i = 0; i < 3; i++) {
                float al = 0.2f + 0.8f * pulse(1.2f, 0.2f * i);
                fill(0xC4B5FD, (int) (255 * al));
                c.drawCircle(56 + 6 * i, 136, 2f, p);
            }
            p.setAlpha(255);
        }
        c.restore();
    }

    private void drawLaptop(Canvas c) {
        r.set(262, 88, 318, 126);
        fill(0x1E1450, 255);
        c.drawRoundRect(r, 3, 3, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xFFA78BFA);
        c.drawRoundRect(r, 3, 3, p);

        tmp.reset();
        tmp.moveTo(254, 126);
        tmp.lineTo(326, 126);
        tmp.lineTo(320, 136);
        tmp.lineTo(260, 136);
        tmp.close();
        fill(0x4C3A9E, 255);
        c.drawPath(tmp, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1f);
        p.setColor(0xFFA78BFA);
        c.drawPath(tmp, p);

        drawFolder(c, 290, 106, 1f, false);
    }

    // الملف يظهر عند خروجه من جهاز ويتلاشى عند دخوله الجهاز الآخر
    private float orbitAlpha(float f) {
        if (f < 0.12f) return f / 0.12f;
        if (f < 0.38f) return 1f;
        if (f < 0.50f) return (0.50f - f) / 0.12f;
        if (f < 0.62f) return (f - 0.50f) / 0.12f;
        if (f < 0.88f) return 1f;
        return (1f - f) / 0.12f;
    }

    private void drawOrbitIcon(Canvas c, int i) {
        float f = (orbitPhase + 0.5f * i) % 1f;
        float alpha = orbitAlpha(f);
        if (alpha <= 0.01f) return;
        int a = (int) (255 * alpha);

        float th = (float) (Math.PI - 2 * Math.PI * f);
        float x = CX + 112 * (float) Math.cos(th);
        float y = CY - 62 * (float) Math.sin(th);
        float rot = -10f * (float) Math.cos(TWO_PI * (clockT + 0.5f * i) / 2f);

        c.save();
        c.translate(x, y);
        c.rotate(rot);
        if (i % 2 == 0) {
            fill(0xA855F7, a);
            c.drawRoundRect(-10, -10, 10, 10, 5, 5, p);
            fill(0xF3E8FF, a);
            c.drawRect(-5, -4, 5, -2, p);
            c.drawRect(-5, 0, 5, 2, p);
        } else {
            fill(0x22C55E, a);
            c.drawRoundRect(-10, -10, 10, 10, 5, 5, p);
            fill(0xDCFCE7, a);
            tmp.reset();
            tmp.moveTo(-6, -4);
            tmp.lineTo(-1, -4);
            tmp.lineTo(1, -2);
            tmp.lineTo(6, -2);
            tmp.lineTo(6, 5);
            tmp.lineTo(-6, 5);
            tmp.close();
            c.drawPath(tmp, p);
        }
        c.restore();
        p.setAlpha(255);
    }
}