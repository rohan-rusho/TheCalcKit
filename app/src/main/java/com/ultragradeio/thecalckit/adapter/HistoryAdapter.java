package com.ultragradeio.thecalckit.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ultragradeio.thecalckit.R;
import com.ultragradeio.thecalckit.database.HistoryEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<HistoryEntity> historyList;

    public HistoryAdapter(List<HistoryEntity> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.history_item_layout, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryEntity entity = historyList.get(position);
        holder.calculatorName.setText(entity.calculatorName);
        holder.inputData.setText(entity.inputData);
        holder.resultData.setText(entity.result);

        // Format the timestamp into a readable date-time string
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault());
        String formattedDate = sdf.format(new Date(entity.timestamp));
        holder.timestamp.setText(formattedDate);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView calculatorName, inputData, resultData, timestamp;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            calculatorName = itemView.findViewById(R.id.tv_calculator_name);
            inputData = itemView.findViewById(R.id.tv_input_data);
            resultData = itemView.findViewById(R.id.tv_result_data);
            timestamp = itemView.findViewById(R.id.tv_timestamp);
        }
    }
}