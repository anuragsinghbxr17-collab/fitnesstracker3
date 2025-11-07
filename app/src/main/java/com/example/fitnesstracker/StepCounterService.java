package com.example.fitnessapp;

import android.app.Service;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.IBinder;
import android.widget.Toast;
import com.example.fitnessapp.models.FitnessData;

public class StepCounterService extends Service implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor stepDetector;
    private FitnessData fitnessData;

    @Override
    public void onCreate() {
        super.onCreate();
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
        }
        fitnessData = loadFitnessData();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (stepDetector != null) {
            sensorManager.registerListener(this, stepDetector, SensorManager.SENSOR_DELAY_FASTEST);
            Toast.makeText(this, "Step counter started", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Step detector not available", Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) {
            fitnessData.resetIfNewDay();
            fitnessData.addSteps(1);
            saveFitnessData(fitnessData);

            // Broadcast update
            Intent updateIntent = new Intent("STEP_UPDATE");
            updateIntent.putExtra("steps", fitnessData.getSteps());
            updateIntent.putExtra("calories", fitnessData.getCalories());
            sendBroadcast(updateIntent);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    private FitnessData loadFitnessData() {
        // Implement SharedPreferences loading
        // Simplified for example
        return new FitnessData();
    }

    private void saveFitnessData(FitnessData data) {
        // Implement SharedPreferences saving
    }
}