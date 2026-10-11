package com.example.wirelessfiletransfer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TransferProgressAdapter extends RecyclerView.Adapter<TransferProgressAdapter.ViewHolder> {

    private ArrayList<String> fileNames;

    public TransferProgressAdapter(ArrayList<String> fileNames) {
        this.fileNames = fileNames;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_progress_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String fileName = fileNames.get(position);
        holder.tvItemFileName.setText(fileName);
    }

    @Override
    public int getItemCount() {
        return fileNames.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemFileName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemFileName = itemView.findViewById(R.id.tvItemFileName);
        }
    }
}