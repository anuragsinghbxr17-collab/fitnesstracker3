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
import com.example.fitnessapp.StepCounterService;

public class StepsFragment extends Fragment {
    private TextView stepsText, caloriesText, stepGoalText;
    private Button startStepCounterBtn, stopStepCounterBtn;
    private boolean isStepCounterRunning = false;

    private BroadcastReceiver stepReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("STEP_UPDATE".equals(intent.getAction())) {
                int steps = intent.getIntExtra("steps", 0);
                double calories = intent.getDoubleExtra("calories", 0.0);
                updateStepDisplay(steps, calories);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_steps, container, false);

        stepsText = view.findViewById(R.id.steps_text);
        caloriesText = view.findViewById(R.id.calories_text);
        stepGoalText = view.findViewById(R.id.step_goal_text);
        startStepCounterBtn = view.findViewById(R.id.start_step_counter_btn);
        stopStepCounterBtn = view.findViewById(R.id.stop_step_counter_btn);

        startStepCounterBtn.setOnClickListener(v -> startStepCounter());
        stopStepCounterBtn.setOnClickListener(v -> stopStepCounter());

        updateButtonStates();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        requireContext().registerReceiver(stepReceiver, new IntentFilter("STEP_UPDATE"));
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(stepReceiver);
    }

    private void startStepCounter() {
        Intent intent = new Intent(requireContext(), StepCounterService.class);
        requireContext().startService(intent);
        isStepCounterRunning = true;
        updateButtonStates();
    }

    private void stopStepCounter() {
        Intent intent = new Intent(requireContext(), StepCounterService.class);
        requireContext().stopService(intent);
        isStepCounterRunning = false;
        updateButtonStates();
    }

    private void updateStepDisplay(int steps, double calories) {
        stepsText.setText("Steps: " + steps);
        caloriesText.setText("Calories: " + String.format("%.1f", calories));
    }

    private void updateButtonStates() {
        startStepCounterBtn.setEnabled(!isStepCounterRunning);
        stopStepCounterBtn.setEnabled(isStepCounterRunning);
    }
}