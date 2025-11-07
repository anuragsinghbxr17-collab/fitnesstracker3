package com.example.fitnessapp.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.fitnessapp.R;
import com.example.fitnessapp.models.FitnessData;

public class HomeFragment extends Fragment {
    private TextView stepsText, caloriesText, stepProgressText, calorieProgressText;
    private com.example.fitnessapp.views.ProgressRing stepProgressRing, calorieProgressRing;
    private HabitTrackerHelper dbHelper;
    private FitnessData fitnessData;

    private BroadcastReceiver stepReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("STEP_UPDATE".equals(intent.getAction())) {
                int steps = intent.getIntExtra("steps", 0);
                double calories = intent.getDoubleExtra("calories", 0.0);
                updateDisplay(steps, calories);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        stepsText = view.findViewById(R.id.steps_text);
        caloriesText = view.findViewById(R.id.calories_text);
        stepProgressText = view.findViewById(R.id.step_progress_text);
        calorieProgressText = view.findViewById(R.id.calorie_progress_text);
        stepProgressRing = view.findViewById(R.id.step_progress_ring);
        calorieProgressRing = view.findViewById(R.id.calorie_progress_ring);

        dbHelper = new HabitTrackerHelper(requireContext());
        fitnessData = dbHelper.loadFitnessData();

        updateDisplay(fitnessData.getSteps(), fitnessData.getCalories());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        requireContext().registerReceiver(stepReceiver, new IntentFilter("STEP_UPDATE"));

        // Refresh data
        fitnessData = dbHelper.loadFitnessData();
        updateDisplay(fitnessData.getSteps(), fitnessData.getCalories());
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(stepReceiver);
    }

    private void updateDisplay(int steps, double calories) {
        stepsText.setText(String.valueOf(steps));
        caloriesText.setText(String.format("%.1f", calories));

        int stepProgress = fitnessData.getStepProgress();
        int calorieProgress = fitnessData.getCalorieProgress();

        stepProgressText.setText(stepProgress + "%");
        calorieProgressText.setText(calorieProgress + "%");

        stepProgressRing.setProgress(stepProgress);
        calorieProgressRing.setProgress(calorieProgress);
    }
}