package com.example.wirelessfiletransfer;

import android.util.Log;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientConnectionManager {

    private static final String TAG = "ClientConnectionManager";
    private static Socket socket;
    private static String serverIp;
    private static int serverPort;

    public interface OnConnectListener {
        void onConnected();
        void onError(String error);
    }

    public interface OnTransferProgressListener {
        void onProgress(int percent);
        void onSuccess();
        void onError(String error);
    }

    // الاتصال بسيرفر الكمبيوتر
    public static void connectToServer(String ip, int port, OnConnectListener listener) {
        serverIp = ip;
        serverPort = port;

        new Thread(() -> {
            try {
                socket = new Socket(serverIp, serverPort);
                Log.d(TAG, "Connected to server successfully: " + serverIp + ":" + serverPort);
                if (listener != null) {
                    listener.onConnected();
                }
            } catch (IOException e) {
                Log.e(TAG, "Connection failed: " + e.getMessage());
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }).start();
    }

    // إرسال ملف من الهاتف إلى الكمبيوتر
    public static void sendFileToComputer(File file, OnTransferProgressListener listener) {
        new Thread(() -> {
            if (socket == null || !socket.isConnected()) {
                if (listener != null) listener.onError("لا يوجد اتصال نشط مع الكمبيوتر");
                return;
            }

            try (DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                 FileInputStream fis = new FileInputStream(file)) {

                // 1. إرسال عدد الملفات (هنا ملف واحد للتجربة أو بناءً على الدบท)
                dos.writeInt(1);

                // 2. إرسال اسم الملف وحجمه
                dos.writeUTF(file.getName());
                dos.writeLong(file.length());

                // 3. إرسال محتوى الملف بايت بايت
                byte[] buffer = new byte[8192];
                long totalSent = 0;
                int bytesRead;
                long fileSize = file.length();

                while ((bytesRead = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, bytesRead);
                    totalSent += bytesRead;

                    if (fileSize > 0 && listener != null) {
                        int percent = (int) ((totalSent * 100) / fileSize);
                        listener.onProgress(percent);
                    }
                }
                dos.flush();

                if (listener != null) {
                    listener.onSuccess();
                }

            } catch (IOException e) {
                Log.e(TAG, "Send file error: " + e.getMessage());
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }).start();
    }

    // إغلاق الاتصال عند الحاجة
    public static void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
