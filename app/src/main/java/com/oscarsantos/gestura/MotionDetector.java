//package com.oscarsantos.gestura;
//
//import android.content.Context;
//import android.hardware.Sensor;
//import android.hardware.SensorEvent;
//import android.hardware.SensorEventListener;
//import android.hardware.SensorManager;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class MotionDetector implements SensorEventListener {
//
//    private static final float SHAKE_THRESHOLD = 1.2f;
//    private static final int CIRCULAR_SAMPLE_SIZE = 10;
//    private static final long DETECTION_COOLDOWN = 300; // 1000 = 1 second between detections
//    private static final float ROTATION_THRESHOLD = 1.2f;
//    private List<Float> zRotationHistory = new ArrayList<>();
//    private static final float Z_ROTATION_MIN = -ROTATION_THRESHOLD;
//    private static final float Z_ROTATION_MAX = ROTATION_THRESHOLD;
//    private static final int ROTATION_WINDOW = 10; //samples analyzed
//
//    private long lastDetectionTime;
//    private float[] gravity = new float[3]; // Gravity vector
//    private static final float ALPHA = 0.8f; // Low-pass filter constant
//
//    private SensorManager sensorManager;
//    private Sensor accelerometer;
//    private Sensor gyroscope;
//    private MotionListener listener;
//
//    public MotionDetector(Context context, MotionListener listener) {
//        this.listener = listener;
//        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
//        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
//        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
//    }
//
//    public void start() {
//        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
//        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
//    }
//
//    public void stop() {
//        sensorManager.unregisterListener(this);
//    }
//
//    @Override
//    public void onSensorChanged(SensorEvent event) {
//        long currentTime = System.currentTimeMillis();
//
//        //trigger only when a set number are determined to be true
//        //trigger only if true within a certain time.
//        //
//
//        //Need a cooldown detection.
//        if(currentTime - lastDetectionTime < DETECTION_COOLDOWN) {
//            return;
//        }
//        lastDetectionTime = currentTime;
//        //record Device movement into the array
//        //Remove oldest element if array is full
//
//        //shake
//        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
//            detectShake(event, currentTime);
//        }
//        //rotation
//        else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
//            detectRotation(event, currentTime);
//        }
//
//
//    }
//
//    private void detectRotation(SensorEvent event, long currentTime) {
//        if(zRotationHistory.size() >= CIRCULAR_SAMPLE_SIZE){
//            zRotationHistory.remove(0); //remove the first element (aka: oldest)
//        }
//        // Gyroscope values (rad/s)
//        float rotX = event.values[0]; // Rotation around X (pitch)
//        float rotY = event.values[1]; // Rotation around Y (roll)
//        float rotZ = event.values[2]; // Rotation around Z (yaw)
//        zRotationHistory.add(rotZ); //add z rotation to the array
//        if (zRotationHistory.size() > ROTATION_WINDOW) {
//            zRotationHistory.remove(0);
//        }
//
//        // Calculate average rotation
//        float avgRotZ = 0;
//        for (float rot : zRotationHistory) {
//            avgRotZ += rot;
//        }
//        avgRotZ /= zRotationHistory.size();
//
//        // Check if rotation is consistent and strong enough
//        boolean isConsistentRotation = isConsistentDirection(zRotationHistory);
//
//        if (isConsistentRotation && Math.abs(avgRotZ) > Z_ROTATION_MIN) {
//            if (avgRotZ > 0) {
//                // Positive Z rotation = Counter-clockwise (when looking at screen)
//                lastDetectionTime = currentTime;
//                zRotationHistory.clear();
//                listener.onMotionDetected(MotionType.COUNTERCLOCKWISE);
//            } else {
//                // Negative Z rotation = Clockwise
//                lastDetectionTime = currentTime;
//                zRotationHistory.clear();
//                listener.onMotionDetected(MotionType.CLOCKWISE);
//            }
//        }
//    }
//
//    private void detectShake(SensorEvent event, long currentTime) {
//        gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * event.values[0];
//        gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * event.values[1];
//        gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * event.values[2];
//
//        // Get linear acceleration (remove gravity)
//        float linearX = event.values[0] - gravity[0];
//        float linearY = event.values[1] - gravity[1];
//        float linearZ = event.values[2] - gravity[2];
//
//        // Calculate total acceleration magnitude
//        float acceleration = (float) Math.sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ);
//
//        if (acceleration > SHAKE_THRESHOLD) {
//            lastDetectionTime = currentTime;
//            listener.onMotionDetected(MotionType.SHAKE);
//        }
//    }
//
//    public boolean isConsistentDirection(List<Float> rotationHistory){
//        // Check if all values have the same sign (all positive or all negative)
//        int positive = 0;
//        int negative = 0;
//
//        for (float val : rotationHistory) {
//            if (Math.abs(val) > ROTATION_THRESHOLD / 2) { // Ignore very small values
//                if (val > 0) positive++;
//                else negative++;
//            }
//        }
//
//        // At least 70% should be in the same direction
//        return (positive > rotationHistory.size() * 0.7) || (negative > rotationHistory.size() * 0.7);
//    }
//
//    @Override
//    public void onAccuracyChanged(Sensor sensor, int accuracy) {
//
//    }
//
//
//}
