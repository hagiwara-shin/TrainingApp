package com.example.trainingapp;

public class TrainingLog {
    private int _id;
    private String date;
    private String body_part;
    private String exercise;
    private double weight;
    private int reps;
    private int sets;
    private double body_weight;
    private String memo;

    public TrainingLog() {
    }

    public TrainingLog(int _id, String date, String body_part, String exercise, double weight, int reps, int sets, double body_weight, String memo) {
        this._id = _id;
        this.date = date;
        this.body_part = body_part;
        this.exercise = exercise;
        this.weight = weight;
        this.reps = reps;
        this.sets = sets;
        this.body_weight = body_weight;
        this.memo = memo;
    }

    public int get_id() {
        return _id;
    }

    public void set_id(int _id) {
        this._id = _id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getBody_part() {
        return body_part;
    }

    public void setBody_part(String body_part) {
        this.body_part = body_part;
    }

    public String getExercise() {
        return exercise;
    }

    public void setExercise(String exercise) {
        this.exercise = exercise;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public double getBody_weight() {
        return body_weight;
    }

    public void setBody_weight(double body_weight) {
        this.body_weight = body_weight;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
