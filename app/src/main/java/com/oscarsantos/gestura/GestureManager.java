package com.oscarsantos.gestura;

import static android.app.PendingIntent.getActivity;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestureManager {
    private Context context;
    private static final String SHARED_PREFERENCE = "GESTURE_PREFERENCES"; //Save/Load Preferences
    private static Map<Button, String> Button_arr = new HashMap<>();
    private static Map<Button, Boolean> Button_state = new HashMap<>(); // Track active state separately
    private static List<Button> shake_arr = new ArrayList<>();
    private static List<Button> counterClockWise_arr = new ArrayList<>();
    private static List<Button> clockWise_arr= new ArrayList<>();

    public GestureManager(Context context){
        this.context = context;
    }

    public static Map<Button, String> getButton_arr(){
        return Button_arr;
    }


    public void initBtnArray(Button btn, String name, GestureFeature.MotionType type){
        Button_arr.put(btn, name);
        Button_state.put(btn, false); // Initially inactive
        btn.setAlpha(0.3f); // Start dimmed
        switch(type) {
            case SHAKE:
                shake_arr.add(btn);
                break;
            case CLOCKWISE:
                clockWise_arr.add(btn);
                break;
            case COUNTER_CLOCKWISE:
                counterClockWise_arr.add(btn);
                break;
        }
    }
    public  void enableFeature(Button btn){
        btn.setAlpha(1.0f); // Fully visible (active)
        Button_state.put(btn, true); // Mark as active
        Toast.makeText(context, "Enabled: " + Button_arr.get(btn), Toast.LENGTH_SHORT).show();
        Log.d("GestureManager", "Enabled button: " + Button_arr.get(btn));

    }
    public  void disableFeature(Button btn){
        btn.setAlpha(0.3f); // Dimmed (inactive)
        Button_state.put(btn, false); // Mark as inactive
        Log.d("GestureManager", "Disabled button: " + Button_arr.get(btn));
    }

    public void setButtonState(Button btn, boolean isActive) {
        btn.setAlpha(isActive ? 1.0f : 0.3f);
        Button_state.put(btn, isActive);
    }

    public  void onShakePress(Button pressed){
        setButtonCondition(pressed, shake_arr);

    }
    public  void onClockWisePress(Button pressed){
        setButtonCondition(pressed, clockWise_arr);

    }
    public  void onCounterClockwisePress(Button pressed){
        setButtonCondition(pressed, counterClockWise_arr);

    }
    private  void setButtonCondition(Button pressed, List<Button> arr){
        Log.d("GestureManager", "setButtonCondition called for: " + Button_arr.get(pressed));

        for (Button btn: arr){
            if (btn.equals(pressed)){
                // Toggle: if active, deactivate it; if inactive, activate it
                boolean currentState = Button_state.getOrDefault(btn, false);
                boolean newState = !currentState;

                if (newState) {
                    enableFeature(btn);
                } else {
                    disableFeature(btn);
                }
                savePreferences(context, Button_arr.get(btn), newState);
            }else{
                // Deactivate all other buttons in this gesture type
                disableFeature(btn);
                savePreferences(context, Button_arr.get(btn), false);
            }
        }
    }

    public static void savePreferences(Context context, String key, boolean value){
        SharedPreferences prefs = context.getSharedPreferences(SHARED_PREFERENCE, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(key, value).apply();
    }
    public static void MovementDetected(Context context, GestureFeature.MotionType type){
        Log.d("GestureManager", "Movement detected: " + type);

        List<Button> buttonList;
        switch(type){
            case SHAKE:
                buttonList = shake_arr;
                break;
            case CLOCKWISE:
                buttonList = clockWise_arr;
                break;
            case COUNTER_CLOCKWISE:
                buttonList = counterClockWise_arr;
                break;
            default:
                Log.e("GestureManager", "Unknown motion type");
                return;
        }

        // Find the enabled button
        Button enabledBtn = findEnabledButton(buttonList);
        if (enabledBtn != null) {
            String featureName = Button_arr.get(enabledBtn);
            GestureFeature feature = GestureFeature.findFeatureByName(featureName);
            if (feature != null) {
                Log.d("GestureManager", "Executing: " + feature.getDisplayName());
                feature.execute(context, enabledBtn);
            }
        } else {
            Log.d("GestureManager", "No enabled button for: " + type);
        }
    }

    private static Button findEnabledButton(List<Button> buttons) {
        for (Button btn : buttons) {
            if (Button_state.getOrDefault(btn, false)) {
                return btn;
            }
        }
        return null;
    }
}