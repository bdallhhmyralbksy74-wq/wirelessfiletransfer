package com.example.wirelessfiletransfer;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BatchFilesAdapter extends RecyclerView.Adapter<BatchFilesAdapter.BatchViewHolder> {

    private Context context;
    private List<Uri> fileUris;
    private OnItemActionListener actionListener;

    public interface OnItemActionListener {
        void onPreviewClick(Uri uri);
        void onRemoveClick(int position);
    }

    public BatchFilesAdapter(Context context, List<Uri> fileUris, OnItemActionListener actionListener) {
        this.context = context;
        this.fileUris = fileUris;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public BatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_batch_file, parent, false);
        return new BatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BatchViewHolder holder, int position) {
        Uri fileUri = fileUris.get(position);

        String fileName = getFileName(context, fileUri);
        long fileSize = getFileSize(context, fileUri);

        holder.tvFileName.setText(fileName);
        holder.tvFileSize.setText(formatSize(fileSize));

        // زر المعاينة
        holder.btnPreview.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onPreviewClick(fileUri);
            }
        });

        // زر الحذف
        holder.btnRemove.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onRemoveClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return fileUris.size();
    }

    public static class BatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName, tvFileSize;
        ImageButton btnPreview, btnRemove;

        public BatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFileName = itemView.findViewById(R.id.tvFileName);
            tvFileSize = itemView.findViewById(R.id.tvFileSize);
            btnPreview = itemView.findViewById(R.id.btnPreview);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }

    public static String getFileName(Context context, Uri uri) {
        String result = "ملف غير معروف";
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex != -1) {
                    result = cursor.getString(nameIndex);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static long getFileSize(Context context, Uri uri) {
        long size = 0;
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIndex != -1) {
                    size = cursor.getLong(sizeIndex);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    public static String formatSize(long sizeBytes) {
        if (sizeBytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(sizeBytes) / Math.log10(1024));
        return String.format("%.1f %s", sizeBytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}