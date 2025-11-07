package com.example.fitnessapp.models;

import java.io.Serializable;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class Habit implements Serializable {
    private String id;
    private String name;
    private String description;
    private int targetDays;
    private int currentStreak;
    private Map<String, Boolean> completionHistory;
    private long reminderTime;
    private boolean reminderEnabled;

    public Habit() {
        completionHistory = new HashMap<>();
    }

    public Habit(String id, String name, String description, int targetDays) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.targetDays = targetDays;
        this.currentStreak = 0;
        this.completionHistory = new HashMap<>();
        this.reminderEnabled = false;
        updateStreak();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getTargetDays() { return targetDays; }
    public void setTargetDays(int targetDays) { this.targetDays = targetDays; }

    public int getCurrentStreak() {
        updateStreak();
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public Map<String, Boolean> getCompletionHistory() { return completionHistory; }
    public void setCompletionHistory(Map<String, Boolean> completionHistory) {
        this.completionHistory = completionHistory;
        updateStreak();
    }

    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }

    public boolean isReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }

    public void markCompleted(String date) {
        completionHistory.put(date, true);
        updateStreak();
    }

    public void markIncomplete(String date) {
        completionHistory.put(date, false);
        updateStreak();
    }

    public void updateStreak() {
        Calendar calendar = Calendar.getInstance();
        int streak = 0;
        boolean foundBreak = false;

        for (int i = 0; i < 365; i++) {
            String date = getDateString(calendar);
            Boolean completed = completionHistory.get(date);

            if (completed != null && completed) {
                if (!foundBreak) {
                    streak++;
                }
            } else {
                foundBreak = true;
            }
            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }
        this.currentStreak = streak;
    }

    private String getDateString(Calendar calendar) {
        return String.format("%d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    public boolean isCompletedToday() {
        Calendar calendar = Calendar.getInstance();
        String today = getDateString(calendar);
        return completionHistory.getOrDefault(today, false);
    }

    public boolean isCompletedOnDate(String date) {
        return completionHistory.getOrDefault(date, false);
    }
}