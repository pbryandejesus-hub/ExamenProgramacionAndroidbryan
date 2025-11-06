package com.example.examenprogramacionbryan.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.examenprogramacionbryan.R;
import com.example.examenprogramacionbryan.database.LogApp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.LogViewHolder> {

    private final List<LogApp> logList;

    public LogAdapter(List<LogApp> logList) {
        this.logList = logList;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.log_item, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogApp log = logList.get(position);
        holder.tvDescription.setText(log.getDescripcion());
        holder.tvOrigin.setText("Origen: " + log.getClaseOrigen());
        holder.tvTimestamp.setText(formatTimestamp(log.getFechaHora()));

        // Agrupar visualmente por operationId
        if (log.getOperationId() != null) {
            int color = getOperationColor(log.getOperationId());
            holder.vOperationIndicator.setBackgroundColor(color);
        } else {
            holder.vOperationIndicator.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private String formatTimestamp(String timestamp) {
        try {
            SimpleDateFormat sdfIn = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat sdfOut = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            Date date = sdfIn.parse(timestamp);
            return sdfOut.format(date);
        } catch (ParseException e) {
            return timestamp; // Devolver el timestamp original si hay un error de formato
        }
    }

    private int getOperationColor(String operationId) {
        // Generar un color basado en el hash del operationId para agrupar visualmente
        int hashCode = operationId.hashCode();
        // Usar un array de colores predefinidos para la agrupación
        int[] colors = {Color.parseColor("#536DFE"), Color.parseColor("#FF4081"), Color.parseColor("#00BCD4"), Color.parseColor("#FFC107")};
        return colors[Math.abs(hashCode) % colors.length];
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescription, tvOrigin, tvTimestamp;
        View vOperationIndicator;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescription = itemView.findViewById(R.id.tvLogDescription);
            tvOrigin = itemView.findViewById(R.id.tvLogOrigin);
            tvTimestamp = itemView.findViewById(R.id.tvLogTimestamp);
            vOperationIndicator = itemView.findViewById(R.id.vOperationIndicator);
        }
    }
}
