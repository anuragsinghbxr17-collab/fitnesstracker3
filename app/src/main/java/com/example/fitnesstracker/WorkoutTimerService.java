package com.example.fitnessapp;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.SystemClock;

public class WorkoutTimerService extends Service {
    private Intent timerIntent;
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long timeSwapBuff = 0L;
    private long updatedTime = 0L;
    private Handler customHandler = new Handler();
    private boolean isRunning = false;
    private boolean isPaused = false;

    private Runnable updateTimerThread = new Runnable() {
        public void run() {
            timeInMilliseconds = SystemClock.uptimeMillis() - startTime;
            updatedTime = timeSwapBuff + timeInMilliseconds;

            int secs = (int) (updatedTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int hours = mins / 60;
            mins = mins % 60;

            timerIntent = new Intent("TIMER_UPDATE");
            timerIntent.putExtra("hours", hours);
            timerIntent.putExtra("minutes", mins);
            timerIntent.putExtra("seconds", secs);
            timerIntent.putExtra("isRunning", isRunning);
            timerIntent.putExtra("isPaused", isPaused);
            sendBroadcast(timerIntent);

            customHandler.postDelayed(this, 1000);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent.getStringExtra("action");

        if ("START".equals(action)) {
            startTimer();
        } else if ("PAUSE".equals(action)) {
            pauseTimer();
        } else if ("RESET".equals(action)) {
            resetTimer();
        } else if ("RESUME".equals(action)) {
            resumeTimer();
        }

        return START_STICKY;
    }

    private void startTimer() {
        startTime = SystemClock.uptimeMillis();
        customHandler.postDelayed(updateTimerThread, 0);
        isRunning = true;
        isPaused = false;
    }

    private void pauseTimer() {
        timeSwapBuff += timeInMilliseconds;
        customHandler.removeCallbacks(updateTimerThread);
        isRunning = false;
        isPaused = true;
    }

    private void resumeTimer() {
        startTime = SystemClock.uptimeMillis();
        customHandler.postDelayed(updateTimerThread, 0);
        isRunning = true;
        isPaused = false;
    }

    private void resetTimer() {
        startTime = 0L;
        timeInMilliseconds = 0L;
        timeSwapBuff = 0L;
        updatedTime = 0L;
        customHandler.removeCallbacks(updateTimerThread);
        isRunning = false;
        isPaused = false;

        // Send reset broadcast
        timerIntent = new Intent("TIMER_UPDATE");
        timerIntent.putExtra("hours", 0);
        timerIntent.putExtra("minutes", 0);
        timerIntent.putExtra("seconds", 0);
        timerIntent.putExtra("isRunning", false);
        timerIntent.putExtra("isPaused", false);
        sendBroadcast(timerIntent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        customHandler.removeCallbacks(updateTimerThread);
    }
}