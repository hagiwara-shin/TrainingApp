package com.example.trainingapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "training_logs";
    private static final int DATABASE_VERSION = 1;
    public DBHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //データベースにテーブルを作成
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE training_logs(");
        sb.append("_id INTEGER PRIMARY KEY,");
        sb.append("date TEXT,");         //トレーニング日
        sb.append("body_part TEXT,");    //部位
        sb.append("exercise TEXT,");     //種目
        sb.append("weight REAL,");       //使用重量
        sb.append("reps INTEGER,");      //rep数
        sb.append("sets INTEGER,");      //set数
        sb.append("body_weight REAL,");       //体重(null可)
        sb.append("memo TEXT");         //メモ(null可)
        sb.append(");");
        String sql = sb.toString();
        db.execSQL(sql);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}
