package com.example.wirelessfiletransfer;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class TransferManager {

    private static final String TAG = "TransferManager";

    // =========================================================
    // الواجهة البرمجية للاستجابة في الوضع الخاص (Auth Response)
    // =========================================================
    public interface OnAuthResponseListener {
        void onAccepted(ArrayList<Uri> approvedFiles);
        void onRejected(String reason);
        void onError(String error);
    }

    // =========================================================
    // واجهة الاستماع لتقدم نقل الملفات العادية
    // =========================================================
    public interface OnTransferListener {
        void onProgress(int fileIndex, String fileName, int progressPercent);
        void onSuccess();
        void onError(String error);
    }

    // =========================================================
    // 1. دالة إرسال طلب النقل التمهيدي (للإصدار الخاص)
    // =========================================================
    public static void sendTransferRequest(Context context, String ip, int port,
                                           ArrayList<Uri> files, OnAuthResponseListener listener) {
        new Thread(() -> {
            try {
                // فتح اتصال سريّ أو مؤقت مع الطرف الآخر (الكمبيوتر)
                Socket socket = new Socket(ip, port);
                OutputStream out = socket.getOutputStream();
                DataOutputStream dataOut = new DataOutputStream(out);

                // هنا يمكنك إرسال رسالة تمهيدية تدل على أنه "طلب نقل خاص" مع عدد الملفات
                dataOut.writeUTF("AUTH_REQUEST:" + files.size());
                dataOut.flush();

                // ملاحظة مؤقتة محاكاة أو بانتظار قراءة الرد من الـ Socket لاحقاً
                // حالياً سنترك بنية الاتصال جاهزة لربطها بقناة الاستقبال القادمة من الكمبيوتر

                // كمثال افتراضي للتجربة ريثما تُبرمج واجهة الكمبيوتر:
                // (يمكنك لاحقاً جعلها تقرأ الرد الفعلي عبر InputStream قادم من الـ socket)

                socket.close();
            } catch (Exception e) {
                Log.e(TAG, "Auth Request Error: " + e.getMessage());
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }).start();
    }

    // =========================================================
    // 2. دالة إرسال الملفات الفعلية (عام أو بعد الموافقة في الخاص)
    // =========================================================
    public static void sendBatchFiles(Context context, String ip, int port,
                                      ArrayList<Uri> files, OnTransferListener listener) {
        new Thread(() -> {
            try {
                for (int i = 0; i < files.size(); i++) {
                    Uri fileUri = files.get(i);
                    String fileName = "file_" + i; // أو استخراج الاسم الحقيقي من الـ Uri

                    // محاكاة التقدم ريثما يتم دمج دفق البيانات (Streams) الكامل للملفات
                    if (listener != null) {
                        listener.onProgress(i, fileName, 50); // نسبة مؤقتة للاختبار
                    }
                }

                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                Log.e(TAG, "Transfer Error: " + e.getMessage());
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }).start();
    }
}