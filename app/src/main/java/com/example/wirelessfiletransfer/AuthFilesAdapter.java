package com.example.wirelessfiletransfer;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;

public class AuthFilesAdapter extends RecyclerView.Adapter<AuthFilesAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Uri> fileUris;
    private final OnPreviewListener previewListener;
    private final HashMap<Uri, Boolean> selectionMap = new HashMap<>();

    public interface OnPreviewListener {
        void onPreview(Uri uri);
    }

    public AuthFilesAdapter(Context context, ArrayList<Uri> fileUris, OnPreviewListener previewListener) {
        this.context = context;
        this.fileUris = fileUris;
        this.previewListener = previewListener;
        for (Uri uri : fileUris) {
            selectionMap.put(uri, true); // كل الملفات محددة افتراضياً
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_auth_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri fileUri = fileUris.get(position);

        String fileName = getFileName(context, fileUri);
        long fileSize = getFileSize(context, fileUri);

        holder.tvFileName.setText(fileName);
        holder.tvFileSize.setText(formatSize(fileSize));

        // تحديد لون ونص أيقونة نوع الملف حسب الامتداد
        applyFileTypeStyle(holder, fileName);

        // إزالة المستمع القديم قبل تعيين الحالة (لتجنب تفعيله أثناء إعادة التدوير بـ RecyclerView)
        holder.checkBoxSelect.setOnCheckedChangeListener(null);
        boolean isSelected = selectionMap.get(fileUri) != null && selectionMap.get(fileUri);
        holder.checkBoxSelect.setChecked(isSelected);

        holder.checkBoxSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            selectionMap.put(fileUri, isChecked);
        });

        holder.btnPreview.setOnClickListener(v -> {
            if (previewListener != null) {
                previewListener.onPreview(fileUri);
            }
        });
    }

    // تحديد شكل أيقونة نوع الملف (اللون + النص) حسب امتداد الملف
    private void applyFileTypeStyle(ViewHolder holder, String fileName) {
        String lowerName = fileName.toLowerCase();

        if (lowerName.endsWith(".pdf")) {
            holder.fileIconContainer.setBackgroundResource(R.drawable.bg_file_icon_pdf);
            holder.tvFileTypeLabel.setText("PDF");
        } else if (lowerName.endsWith(".doc") || lowerName.endsWith(".docx")) {
            holder.fileIconContainer.setBackgroundResource(R.drawable.bg_file_icon_doc);
            holder.tvFileTypeLabel.setText("DOCX");
        } else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")) {
            holder.fileIconContainer.setBackgroundResource(R.drawable.bg_file_icon_imge);
            holder.tvFileTypeLabel.setText("IMG");
        } else if (lowerName.endsWith(".zip") || lowerName.endsWith(".rar")) {
            holder.fileIconContainer.setBackgroundResource(R.drawable.bg_file_icon_zip);
            holder.tvFileTypeLabel.setText("ZIP");
        } else {
            holder.fileIconContainer.setBackgroundResource(R.drawable.bg_file_icon_default);
            String ext = lowerName.contains(".") ? lowerName.substring(lowerName.lastIndexOf('.') + 1) : "FILE";
            holder.tvFileTypeLabel.setText(ext.toUpperCase());
        }
    }

    @Override
    public int getItemCount() {
        return fileUris.size();
    }

    public HashMap<Uri, Boolean> getSelectionMap() {
        return selectionMap;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName, tvFileSize, tvFileTypeLabel;
        CheckBox checkBoxSelect;
        FrameLayout fileIconContainer;
        android.widget.ImageButton btnPreview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvFileSize = itemView.findViewById(R.id.tvFileSize);
            tvFileTypeLabel = itemView.findViewById(R.id.tvFileTypeLabel);
            fileIconContainer = itemView.findViewById(R.id.fileIconContainer);
            checkBoxSelect = itemView.findViewById(R.id.checkboxFileSelect);
            btnPreview = itemView.findViewById(R.id.btnPreview);
        }
    }

    private String getFileName(Context context, Uri uri) {
        String result = "unknown_file";
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index != -1) {
                    result = cursor.getString(index);
                }
            }
        } catch (Exception e) {
            result = uri.getLastPathSegment();
        }
        return result != null ? result : "unknown_file";
    }

    private long getFileSize(Context context, Uri uri) {
        long size = 0;
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (index != -1) {
                    size = cursor.getLong(index);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    private String formatSize(long sizeBytes) {
        if (sizeBytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(sizeBytes) / Math.log10(1024));
        return String.format("%.1f %s", sizeBytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}