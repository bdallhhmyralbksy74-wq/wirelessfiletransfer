package com.example.wirelessfiletransfer;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ReceiverManager {

    private static final String TAG = "ReceiverManager";
    private static boolean isRunning = false;
    private static ServerSocket serverSocket;

    public interface OnReceiveListener {
        void onReceiveRequested(String senderIp, int totalFiles, OnDecisionCallback callback);
        void onProgress(String fileName, int percent);
        void onSuccess(String savedPath);
        void onError(String error);
    }

    public interface OnDecisionCallback {
        void onAccept();
        void onReject();
    }

    // بدء تشغيل السيرفر للاستماع للاتصالات الواردة
    public static void startServer(Context context, int port, OnReceiveListener listener) {
        if (isRunning) return;

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                isRunning = true;
                Log.d(TAG, "Server started on port: " + port);

                while (isRunning) {
                    Socket socket = serverSocket.accept();
                    String senderIp = socket.getInetAddress().getHostAddress();

                    try (DataInputStream dis = new DataInputStream(socket.getInputStream())) {
                        // 1. قراءة عدد الملفات القادمة
                        int totalFiles = dis.readInt();

                        // 2. سؤال المستخدم أو إعطاء القرار (محاكاة أو عبر الواجهة)
                        if (listener != null) {
                            listener.onReceiveRequested(senderIp, totalFiles, new OnDecisionCallback() {
                                @Override
                                public void onAccept() {
                                    // إذا وافق المستخدم، نبدأ استقبال الملفات وحفظها
                                    receiveAndSaveFiles(context, dis, totalFiles, listener);
                                }

                                @Override
                                public void onReject() {
                                    // إذا رفض، نغلق السوكت
                                    try {
                                        socket.close();
                                    } catch (Exception ignored) {}
                                }
                            });
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading stream: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Server error: " + e.getMessage());
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }).start();
    }

    private static void receiveAndSaveFiles(Context context, DataInputStream dis, int totalFiles, OnReceiveListener listener) {
        try {
            File downloadDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "WirelessTransfer");
            if (!downloadDir.exists()) {
                downloadDir.mkdirs();
            }

            for (int i = 0; i < totalFiles; i++) {
                String fileName = dis.readUTF();
                long fileSize = dis.readLong();

                File outFile = new File(downloadDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    byte[] buffer = new byte[8192];
                    long totalReceived = 0;
                    int bytesRead;

                    while (totalReceived < fileSize && (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize - totalReceived))) != -1) {
                        fos.write(buffer, 0, bytesRead);
                        totalReceived += bytesRead;

                        if (fileSize > 0 && listener != null) {
                            int percent = (int) ((totalReceived * 100) / fileSize);
                            listener.onProgress(fileName, percent);
                        }
                    }
                    fos.flush();
                }
            }

            if (listener != null) {
                listener.onSuccess(downloadDir.getAbsolutePath());
            }

        } catch (Exception e) {
            Log.e(TAG, "Save file error: " + e.getMessage());
            if (listener != null) {
                listener.onError(e.getMessage());
            }
        }
    }

    public static void stopServer() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}