package com.example.trainingapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Date;
import java.text.SimpleDateFormat;


/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InputFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InputFragment extends Fragment {
    private DBHelper _helper;

    private Spinner spPart;
    private Spinner spExercise;
    private String selectedPart;
    private String selectedExercise;
    private double weight;
    private int reps;

    //セットごとの重量とレップ数のリスト、データベース保存用
    private List<double[]> setData;
    //セットセットごとの重量とレップ数のリスト、リストビュー表示用
    private List<String> setList;
    private ArrayAdapter<String> adapter;
    //前回のセットのリスト、リストビュー表示用
    private List<String> prevSetList;
    private ArrayAdapter<String> prevAdapter;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public InputFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment InputFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static InputFragment newInstance(String param1, String param2) {
        InputFragment fragment = new InputFragment();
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
        _helper = new DBHelper(getContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_input, container, false);

        //データベース保存用とリスト表示用の配列を用意
        setData = new ArrayList<>();
        setList = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_list_item_1, setList
        );
        ListView lvSets = view.findViewById(R.id.lvSets);
        lvSets.setAdapter(adapter);

        //前回のセットのリストを表示するための配列を用意
        prevSetList = new ArrayList<>();
        prevAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_list_item_1, prevSetList
        );
        ListView lvPrevSets = view.findViewById(R.id.lvPrevSets);
        lvPrevSets.setAdapter(prevAdapter);

        //スピナーのid取得
        spPart = view.findViewById(R.id.spPart);
        spExercise = view.findViewById(R.id.spExercise);

        //スピナーに表示する情報を決めるメソッドの呼び出し
        setupSpinners(view);

        //種目スピナーから、選択した種目を保存
        spExercise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                selectedExercise = parent.getItemAtPosition(position).toString();
                //前回のデータを取得してリストビューに表示
                prevSetList.clear();
                SQLiteDatabase db = _helper.getReadableDatabase();
                Cursor cursor = db.rawQuery(
                        "SELECT weight,reps FROM training_logs "+
                                "WHERE exercise = ? AND date = (SELECT MAX(date) FROM training_logs" +
                                " WHERE exercise = ?)",
                        new String[]{selectedExercise,selectedExercise});
                while (cursor.moveToNext()) {
                    String prevWeight = String.valueOf(cursor.getDouble(0));
                    String prevReps = String.valueOf(cursor.getInt(1));
                    prevSetList.add(prevWeight + "kg × " + prevReps + "reps");


                }
                prevAdapter.notifyDataSetChanged();
                cursor.close();

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        lvSets.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                setList.remove(position);
                setData.remove(position);
                adapter.notifyDataSetChanged();
                return true;
            }

        });

        Button btSet = view.findViewById(R.id.btSet);
        btSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onButtonSet(view);
            }
        });
        Button btSave = view.findViewById(R.id.btSave);
        btSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onButtonSave(view);
            }
        });


        return view;
    }

    private void setupSpinners(View view) {
        // トレーニング種目の文字列配列を作成
        String[] chestExercises = {"ベンチプレス", "インクラインベンチプレス", "マシンフライ", "ディップス"};
        String[] backExercises = {"懸垂", "ラットプルダウン", "ベントオーバーローイング", "ワンハンドローイング", "マシンローイング", "プルオーバー", "ハーフデッドリフト"};
        String[] shoulderExercise = {"ショルダープレス", "フロントレイズ", "サイドレイズ", "リアレイズ", "リアデルト"};
        String[] armExercises = {"アームカール", "ハンマーカール", "インクラインアームカール", "フレンチプレス", "ケーブルプレスダウン", "トライセプスエクステンション"};
        String[] legExercises = {"スクワット", "レッグプレス", "レッグエクステンション", "レッグカール", "ブルガリアンスクワット"};


        //部位選択スピナーでの指定部位から、種目選択スピナーで表示する項目を変更
        spPart.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPart = parent.getItemAtPosition(position).toString();

                String[] exercises;
                if (selectedPart.equals("胸")) {
                    exercises = chestExercises;
                } else if (selectedPart.equals("背中")) {
                    exercises = backExercises;
                } else if (selectedPart.equals("肩")) {
                    exercises = shoulderExercise;
                } else if (selectedPart.equals("腕")) {
                    exercises = armExercises;
                } else if (selectedPart.equals("脚")) {
                    exercises = legExercises;
                } else {
                    exercises = new String[]{};
                }
                ArrayAdapter<String> exerciseAdapter = new ArrayAdapter<>(
                        getContext(), android.R.layout.simple_spinner_dropdown_item, exercises);
                exerciseAdapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item);
                spExercise.setAdapter(exerciseAdapter);



            }


            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    //セット追加ボタンで、セットの内容をリストに追加し、データベースに保存、重量とレップ数のクリア
    public void onButtonSet(View view) {
        EditText etWeight = view.findViewById(R.id.etWeight);
        EditText etReps = view.findViewById(R.id.etReps);

        if (etWeight.getText().toString().isEmpty() || etReps.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), R.string.ts_warnInput, Toast.LENGTH_LONG).show();
            return;
        }
        weight = Double.parseDouble(etWeight.getText().toString());
        reps = Integer.parseInt(etReps.getText().toString());

        //データベース保存用に、重量とレップ数を配列にする
        setData.add(new double[]{weight, reps});

        //何セット目か、重量とレップ数を文字列にしてリスト表示
        String display = setData.size() + "セット目：" + weight + "kg × " + reps + "reps";
        setList.add(display);
        adapter.notifyDataSetChanged();

        //edittextの重量とレップ数をリセット
        etWeight.setText("");
        etReps.setText("");

    }

    public void onButtonSave(View view) {
        SQLiteDatabase connection = _helper.getWritableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String date = sdf.format(new Date());
        EditText etMemo = view.findViewById(R.id.etMemo);
        String memo = etMemo.getText().toString();

        if (setData.size() == 0) {
            Toast.makeText(getContext(), R.string.ts_warnSets, Toast.LENGTH_LONG).show();
            return;
        }

        //セットの回数分データ保存
        SQLiteStatement stmt = connection.compileStatement(
                "INSERT INTO training_logs(" +
                        "date,body_part,exercise,weight,reps,sets,memo)" +
                        "values(?,?,?,?,?,?,?)");

        connection.beginTransaction();
        try {

            for (int i = 0; i < setData.size(); i++) {
                weight = setData.get(i)[0];
                reps = (int) setData.get(i)[1];
                int sets = i + 1;

                stmt.bindString(1, date);
                stmt.bindString(2, selectedPart);
                stmt.bindString(3, selectedExercise);
                stmt.bindDouble(4, weight);
                stmt.bindLong(5, reps);
                stmt.bindLong(6, sets);
                stmt.bindString(7, memo);
                stmt.executeInsert();
            }
            setData.clear();
            setList.clear();
            adapter.notifyDataSetChanged();
            etMemo.setText("");
            Toast.makeText(getContext(), R.string.ts_save, Toast.LENGTH_LONG).show();
            connection.setTransactionSuccessful();
        } finally {
            connection.endTransaction();
        }
    }

}