package com.example.trainingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TrainingLogAdapter extends RecyclerView.Adapter<TrainingLogAdapter.TrainingLogViewHolder> {
    private List<TrainingLog>logList;


    public TrainingLogAdapter(List<TrainingLog> logList) {
        this.logList = logList;
    }

@NonNull
@Override
    public TrainingLogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_training_log,parent,false);
        return new TrainingLogViewHolder(view);


    }

    @Override
    public void onBindViewHolder(@NonNull TrainingLogViewHolder holder, int position) {
        TrainingLog log = logList.get(position);
        holder.tvExercise.setText(log.getExercise());
        holder.tvWeightReps.setText(log.getWeight() + "kg × " + log.getReps() + "reps");
        holder.tvMemo.setText(log.getMemo());
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public void setLogList(List<TrainingLog> logList) {
        this.logList = logList;
        notifyDataSetChanged();
    }

    static class TrainingLogViewHolder extends RecyclerView.ViewHolder{
        TextView tvExercise;
        TextView tvWeightReps;
        TextView tvMemo;
        public TrainingLogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExercise = itemView.findViewById(R.id.tvExercise);
            tvWeightReps = itemView.findViewById(R.id.tvWeightReps);
            tvMemo = itemView.findViewById(R.id.tvMemo);
        }
    }
}
