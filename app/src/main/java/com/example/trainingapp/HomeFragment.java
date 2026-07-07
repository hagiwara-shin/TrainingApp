package com.example.trainingapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeFragment extends Fragment {
    private DBHelper _helper;
    private SQLiteDatabase db;
    private Cursor cursor;

    private double maxWeight = 0;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment HomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        _helper = new DBHelper(getContext());
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view =inflater.inflate(R.layout.fragment_home,container,false);

        showMaxWeight(view,"胸",R.id.tvChestExercise,R.id.tvChestMax);
        showMaxWeight(view,"背中",R.id.tvBackExercise,R.id.tvBackMax);
        showMaxWeight(view,"肩",R.id.tvShoulderExercise,R.id.tvShoulderMax);
        showMaxWeight(view,"腕",R.id.tvArmExercise,R.id.tvArmMax);
        showMaxWeight(view,"脚",R.id.tvLegExercise,R.id.tvLegMax);

        showLastTrainingParts(view);

        return view;
    }

    //指定した部位のMAX重量・種目・日付をDBから取得してtextviewに表示
    private void showMaxWeight(View view,String bodyPart,int exerciseViewId,int maxViewId){
        db = _helper.getReadableDatabase();
        cursor = db.rawQuery(
                "SELECT exercise,weight,reps,date FROM training_logs "+
                "WHERE body_part = ? "+
                "ORDER BY weight DESC LIMIT 1",
                new String[]{bodyPart});

        TextView tvExercise = view.findViewById(exerciseViewId);
        TextView tvMax = view.findViewById(maxViewId);

        if(cursor.moveToFirst()) {
            String exercise = cursor.getString(0);
            double weight = cursor.getDouble(1);
            int reps = cursor.getInt(2);
            String date = cursor.getString(3);
            tvExercise.setText(exercise);
            tvMax.setText(calculateMax(weight,reps) + "kg (" + date + ")");
        }
        cursor.close();
    }
    //RM推定式を使ってMAX重量を計算、rep数によってBrzycki式とO’Conner式の使い分け
    private double calculateMax(double weight,int reps){
        //Brzycki式 1RM = 重量 × 36 / (37 - 回数) 15reps未満で使用
        if (reps < 15){
            maxWeight = Math.round(weight * 36 / (37 - reps));

        //O'Conner式 1RM = 重量 × (1 + 0.025 × 回数) 15reps以上で使用
        }else{
            maxWeight = Math.round(weight * (1 + 0.025 * reps));
        }
        return maxWeight;

    }
    //前回のトレーニング部位と日付をtextviewに表示
    private void showLastTrainingParts(View view){
        db = _helper.getReadableDatabase();
        Cursor dateCursor = db.rawQuery(
                "SELECT MAX(date) FROM training_logs",null
        );

        if(!dateCursor.moveToFirst() || dateCursor.getString(0) == null){
            dateCursor.close();
            return;
        }
        String lastDate = dateCursor.getString(0);
        dateCursor.close();

        cursor = db.rawQuery(
                "SELECT DISTINCT body_part FROM training_logs WHERE date = ?",
                new String[]{lastDate}
        );
        StringBuilder parts = new StringBuilder();
        while(cursor.moveToNext()){
            if(parts.length() > 0){
                parts.append("・");
            }
            parts.append(cursor.getString(0));
        }
        cursor.close();

        TextView tvLastTrainingParts = view.findViewById(R.id.tvLastTrainingParts);
        tvLastTrainingParts.setText(lastDate + ":" + parts.toString());
    }
}