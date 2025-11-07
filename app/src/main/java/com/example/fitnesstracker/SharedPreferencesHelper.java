package com.example.fitnessapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.example.fitnessapp.models.Habit;
import com.example.fitnessapp.models.FitnessData;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPreferencesHelper {
    private static final String PREF_NAME = "FitnessAppPrefs";
    private static final String KEY_HABITS = "habits";
    private static final String KEY_FITNESS_DATA = "fitness_data";
    private static final String KEY_STEP_GOAL = "step_goal";
    private static final String KEY_CALORIE_GOAL = "calorie_goal";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Habit methods
    public void saveHabits(List<Habit> habits) {
        String json = gson.toJson(habits);
        sharedPreferences.edit().putString(KEY_HABITS, json).apply();
    }

    public List<Habit> loadHabits() {
        String json = sharedPreferences.getString(KEY_HABITS, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Habit>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return new ArrayList<>();
    }

    // Fitness data methods
    public void saveFitnessData(FitnessData data) {
        String json = gson.toJson(data);
        sharedPreferences.edit().putString(KEY_FITNESS_DATA, json).apply();
    }

    public FitnessData loadFitnessData() {
        String json = sharedPreferences.getString(KEY_FITNESS_DATA, null);
        if (json != null) {
            return gson.fromJson(json, FitnessData.class);
        }
        return new FitnessData();
    }

    // Goals methods
    public void saveGoals(int stepGoal, int calorieGoal) {
        sharedPreferences.edit()
                .putInt(KEY_STEP_GOAL, stepGoal)
                .putInt(KEY_CALORIE_GOAL, calorieGoal)
                .apply();

        // Update fitness data with new goals
        FitnessData data = loadFitnessData();
        data.setDailyStepGoal(stepGoal);
        data.setDailyCalorieGoal(calorieGoal);
        saveFitnessData(data);
    }

    public int[] loadGoals() {
        int stepGoal = sharedPreferences.getInt(KEY_STEP_GOAL, 10000);
        int calorieGoal = sharedPreferences.getInt(KEY_CALORIE_GOAL, 400);
        return new int[]{stepGoal, calorieGoal};
    }

    // Clear all data (for testing/reset)
    public void clearAllData() {
        sharedPreferences.edit().clear().apply();
    }

    // Check if first time app launch
    public boolean isFirstLaunch() {
        boolean firstLaunch = sharedPreferences.getBoolean("first_launch", true);
        if (firstLaunch) {
            sharedPreferences.edit().putBoolean("first_launch", false).apply();
        }
        return firstLaunch;
    }

    // Save user preferences
    public void saveNotificationPreference(boolean enabled) {
        sharedPreferences.edit().putBoolean("notifications_enabled", enabled).apply();
    }

    public boolean getNotificationPreference() {
        return sharedPreferences.getBoolean("notifications_enabled", true);
    }

    // Save last sync time
    public void saveLastSyncTime(long time) {
        sharedPreferences.edit().putLong("last_sync_time", time).apply();
    }

    public long getLastSyncTime() {
        return sharedPreferences.getLong("last_sync_time", 0);
    }
}