package com.example.fitnessapp.models;

import java.io.Serializable;
import java.util.Calendar;

public class FitnessData implements Serializable {
    private int steps;
    private double calories;
    private long lastUpdated;
    private int dailyStepGoal;
    private int dailyCalorieGoal;

    public FitnessData() {
        this.steps = 0;
        this.calories = 0.0;
        this.lastUpdated = System.currentTimeMillis();
        this.dailyStepGoal = 10000;
        this.dailyCalorieGoal = 400;
    }

    // Getters and setters
    public int getSteps() { return steps; }
    public void setSteps(int steps) { this.steps = steps; }

    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }

    public int getDailyStepGoal() { return dailyStepGoal; }
    public void setDailyStepGoal(int dailyStepGoal) { this.dailyStepGoal = dailyStepGoal; }

    public int getDailyCalorieGoal() { return dailyCalorieGoal; }
    public void setDailyCalorieGoal(int dailyCalorieGoal) { this.dailyCalorieGoal = dailyCalorieGoal; }

    public void resetIfNewDay() {
        Calendar today = Calendar.getInstance();
        Calendar lastUpdate = Calendar.getInstance();
        lastUpdate.setTimeInMillis(lastUpdated);

        if (today.get(Calendar.DAY_OF_YEAR) != lastUpdate.get(Calendar.DAY_OF_YEAR) ||
                today.get(Calendar.YEAR) != lastUpdate.get(Calendar.YEAR)) {
            steps = 0;
            calories = 0.0;
            lastUpdated = System.currentTimeMillis();
        }
    }

    public void addSteps(int newSteps) {
        this.steps += newSteps;
        this.calories = this.steps * 0.04;
        this.lastUpdated = System.currentTimeMillis();
    }

    public int getStepProgress() {
        if (dailyStepGoal == 0) return 0;
        return Math.min((int) ((steps * 100.0) / dailyStepGoal), 100);
    }

    public int getCalorieProgress() {
        if (dailyCalorieGoal == 0) return 0;
        return Math.min((int) ((calories * 100.0) / dailyCalorieGoal), 100);
    }
}