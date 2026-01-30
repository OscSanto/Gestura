package com.oscarsantos.gestura;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.oscarsantos.gestura.databinding.ActivityMainBinding;

import android.view.Menu;
import android.view.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private AppBarConfiguration appBarConfiguration;
    private ActivityMainBinding binding;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Vibrator vibrator;

    // Double jerk detection - State machine approach
    private static final float JERK_THRESHOLD = 8.0f; // Strong jerk threshold (m/s²)
    private static final float CENTER_THRESHOLD = 4.0f; // Back to center threshold
    private long lastDetectionTime = 0;
    private static final long DETECTION_COOLDOWN = 1000; // 1 second between detections
    private static final long MAX_GESTURE_TIME = 800; // Max 0.8 seconds for double jerk

    private enum JerkState { IDLE, FIRST_RIGHT, FIRST_LEFT }
    private JerkState jerkState = JerkState.IDLE;
    private long gestureStartTime = 0;
    private boolean returnedToCenter = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph()).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        binding.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAnchorView(R.id.fab)
                        .setAction("Action", null).show();
            }
        });
        //Sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null){
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    }

    //Need Continous monitoring on the mainActivity class.
    //Open app, closed app, minimized app
    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0]; // X-axis: positive = right, negative = left
            long currentTime = System.currentTimeMillis();

            // Check if in cooldown period
            if ((currentTime - lastDetectionTime) < DETECTION_COOLDOWN) {
                return;
            }

            // Check for timeout
            if (jerkState != JerkState.IDLE && (currentTime - gestureStartTime) > MAX_GESTURE_TIME) {
                Log.d("JerkDetector", "Gesture timeout - reset");
                jerkState = JerkState.IDLE;
                returnedToCenter = false;
            }

            // State machine for double jerk detection
            switch (jerkState) {
                case IDLE:
                    // Waiting for first jerk
                    if (x > JERK_THRESHOLD) {
                        // First RIGHT jerk detected
                        jerkState = JerkState.FIRST_RIGHT;
                        gestureStartTime = currentTime;
                        returnedToCenter = false;
                        Log.d("JerkDetector", String.format("First RIGHT jerk: %.2f", x));
                    } else if (x < -JERK_THRESHOLD) {
                        // First LEFT jerk detected
                        jerkState = JerkState.FIRST_LEFT;
                        gestureStartTime = currentTime;
                        returnedToCenter = false;
                        Log.d("JerkDetector", String.format("First LEFT jerk: %.2f", x));
                    }
                    break;

                case FIRST_RIGHT:
                    // Detected first right jerk, waiting for return to center then second jerk
                    if (Math.abs(x) < CENTER_THRESHOLD) {
                        // Returned to center
                        returnedToCenter = true;
                    } else if (returnedToCenter && x > JERK_THRESHOLD) {
                        // Second RIGHT jerk detected - COMPLETE!
                        Log.d("JerkDetector", String.format("Second RIGHT jerk - TRIGGERED! %.2f", x));
                        GestureManager.MovementDetected(getApplicationContext(), GestureFeature.MotionType.CLOCKWISE);
                        jerkState = JerkState.IDLE;
                        returnedToCenter = false;
                        lastDetectionTime = currentTime;
                    } else if (x < -JERK_THRESHOLD) {
                        // Jerked in opposite direction - reset
                        Log.d("JerkDetector", "Wrong direction - reset");
                        jerkState = JerkState.IDLE;
                        returnedToCenter = false;
                    }
                    break;

                case FIRST_LEFT:
                    // Detected first left jerk, waiting for return to center then second jerk
                    if (Math.abs(x) < CENTER_THRESHOLD) {
                        // Returned to center
                        returnedToCenter = true;
                    } else if (returnedToCenter && x < -JERK_THRESHOLD) {
                        // Second LEFT jerk detected - COMPLETE!
                        Log.d("JerkDetector", String.format("Second LEFT jerk - TRIGGERED! %.2f", x));
                        GestureManager.MovementDetected(getApplicationContext(), GestureFeature.MotionType.COUNTER_CLOCKWISE);
                        jerkState = JerkState.IDLE;
                        returnedToCenter = false;
                        lastDetectionTime = currentTime;
                    } else if (x > JERK_THRESHOLD) {
                        // Jerked in opposite direction - reset
                        Log.d("JerkDetector", "Wrong direction - reset");
                        jerkState = JerkState.IDLE;
                        returnedToCenter = false;
                    }
                    break;
            }
        }
    }

//    private void onClockwiseDetected() {
//        Log.d("RotationDetector", "-> Clockwise motion triggered!");
//        // Vibrate as feedback
//        DeviceControls.vibrate(vibrator, 200);
//        // Your action for clockwise rotation here
//
//    }
//
//    private void onCounterClockwiseDetected() {
//        Log.d("RotationDetector", "<- Counter-clockwise motion triggered!");
//        // Vibrate as feedback
//        DeviceControls.vibrate(vibrator, 200);
//        // Your action for counter-clockwise rotation here
//    }
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }




}
