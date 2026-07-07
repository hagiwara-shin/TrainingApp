package com.example.trainingapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CalenderFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CalenderFragment extends Fragment {


    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public CalenderFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CalenderFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CalenderFragment newInstance(String param1, String param2) {
        CalenderFragment fragment = new CalenderFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calender, container, false);
        RecyclerView rvTrainingLog = view.findViewById(R.id.rvTrainingLog);
        rvTrainingLog.setLayoutManager(new LinearLayoutManager(getContext()));
        List<TrainingLog> logList = new ArrayList<>();
        TrainingLogAdapter adapter = new TrainingLogAdapter(logList);
        rvTrainingLog.setAdapter(adapter);

        CalendarView cvCalender = view.findViewById(R.id.calendarView);
        cvCalender.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                String selectedDate = String.format("%04d-%02d-%02d",year,month + 1,dayOfMonth);
                adapter.setLogList(getLogsByDate(selectedDate));
            }
        });


        return view;
    }

    //データベースに接続して、選択した日付のトレーニングを取得
    private List<TrainingLog> getLogsByDate(String selectedDate) {
        DBHelper _helper = new DBHelper(getContext());
        SQLiteDatabase db = _helper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM training_logs WHERE date = ?",
                new String[]{selectedDate}
        );
        List<TrainingLog> resultList = new ArrayList<>();
        while (cursor.moveToNext()){
            int _id = cursor.getInt(0);
            String date = cursor.getString(1);
            String body_part = cursor.getString(2);
            String exercise = cursor.getString(3);
            double weight = cursor.getDouble(4);
            int reps = cursor.getInt(5);
            int sets = cursor.getInt(6);
            double body_weight = cursor.getDouble(7);
            String memo = cursor.getString(8);
            TrainingLog log = new TrainingLog(_id,date,body_part,exercise,weight,reps,sets,body_weight,memo);
            resultList.add(log);
        }
        cursor.close();


        return resultList;
    }
}