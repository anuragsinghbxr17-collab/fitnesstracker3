package com.example.fitnessapp.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.fitnessapp.R;
import com.example.fitnessapp.WorkoutTimerService;

public class TimerFragment extends Fragment {
    private TextView timerText;
    private Button startBtn, pauseBtn, resetBtn, resumeBtn;
    private boolean isRunning = false;
    private boolean isPaused = false;

    private BroadcastReceiver timerReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("TIMER_UPDATE".equals(intent.getAction())) {
                int hours = intent.getIntExtra("hours", 0);
                int minutes = intent.getIntExtra("minutes", 0);
                int seconds = intent.getIntExtra("seconds", 0);
                isRunning = intent.getBooleanExtra("isRunning", false);
                isPaused = intent.getBooleanExtra("isPaused", false);

                updateTimerDisplay(hours, minutes, seconds);
                updateButtonStates();
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        timerText = view.findViewById(R.id.timer_text);
        startBtn = view.findViewById(R.id.start_btn);
        pauseBtn = view.findViewById(R.id.pause_btn);
        resetBtn = view.findViewById(R.id.reset_btn);
        resumeBtn = view.findViewById(R.id.resume_btn);

        startBtn.setOnClickListener(v -> startTimer());
        pauseBtn.setOnClickListener(v -> pauseTimer());
        resetBtn.setOnClickListener(v -> resetTimer());
        resumeBtn.setOnClickListener(v -> resumeTimer());

        updateButtonStates();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        requireContext().registerReceiver(timerReceiver, new IntentFilter("TIMER_UPDATE"));
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(timerReceiver);
    }

    private void startTimer() {
        Intent intent = new Intent(requireContext(), WorkoutTimerService.class);
        intent.putExtra("action", "START");
        requireContext().startService(intent);
    }

    private void pauseTimer() {
        Intent intent = new Intent(requireContext(), WorkoutTimerService.class);
        intent.putExtra("action", "PAUSE");
        requireContext().startService(intent);
    }

    private void resumeTimer() {
        Intent intent = new Intent(requireContext(), WorkoutTimerService.class);
        intent.putExtra("action", "RESUME");
        requireContext().startService(intent);
    }

    private void resetTimer() {
        Intent intent = new Intent(requireContext(), WorkoutTimerService.class);
        intent.putExtra("action", "RESET");
        requireContext().startService(intent);
    }

    private void updateTimerDisplay(int hours, int minutes, int seconds) {
        String time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        timerText.setText(time);
    }

    private void updateButtonStates() {
        startBtn.setEnabled(!isRunning && !isPaused);
        pauseBtn.setEnabled(isRunning && !isPaused);
        resumeBtn.setEnabled(isPaused);
        resetBtn.setEnabled(!isRunning || isPaused);
    }
}