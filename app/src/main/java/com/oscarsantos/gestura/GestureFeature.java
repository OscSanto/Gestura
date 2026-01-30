package com.oscarsantos.gestura;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.provider.MediaStore;
import android.view.KeyEvent;
import android.view.View;

import java.util.EnumSet;

public enum GestureFeature{
    VOLUME_UP("Volume up", MotionType.CLOCKWISE, "VOLUME_UP") {
        @Override
        public void execute(Context context, View view) {
            //here go to GestureManager
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI
            );
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    },
    VOLUME_DOWN("Volume down", MotionType.COUNTER_CLOCKWISE, "VOLUME_DOWN") {
        @Override
        public void execute(Context context, View view) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI
            );
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    },
    NEXT_SONG("Next song", MotionType.CLOCKWISE, "NEXT_SONG") {
        @Override
        public void execute(Context context, View view) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            KeyEvent downEvent = new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_NEXT);
            audioManager.dispatchMediaKeyEvent(downEvent);
            KeyEvent upEvent = new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_NEXT);
            audioManager.dispatchMediaKeyEvent(upEvent);
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    },
    PREVIOUS_SONG("Previous song", MotionType.COUNTER_CLOCKWISE, "PREVIOUS_SONG") {
        @Override
        public void execute(Context context, View view) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            KeyEvent downEvent = new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            audioManager.dispatchMediaKeyEvent(downEvent);
            KeyEvent upEvent = new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            audioManager.dispatchMediaKeyEvent(upEvent);
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    },
    PAUSE_PLAY("Pause/Play", MotionType.SHAKE, "PAUSE_PLAY") {
        @Override
        public void execute(Context context, View view) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            KeyEvent downEvent = new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            audioManager.dispatchMediaKeyEvent(downEvent);
            KeyEvent upEvent = new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            audioManager.dispatchMediaKeyEvent(upEvent);
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    },
    CAMERA("Camera", MotionType.SHAKE, "CAMERA") {
        @Override
        public void execute(Context context, View view) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
        @Override
        public void LOGGER(String displayName) {
            System.out.println(displayName);
        }
    };

    public enum MotionType {
        SHAKE,
        CLOCKWISE,
        COUNTER_CLOCKWISE
    }

    private String DisplayName;
    private MotionType Type;
    private String Name;

    GestureFeature(String displayName, Enum<MotionType> type, String name){
        this.DisplayName = displayName;
        this.Type = (MotionType) type;
        this.Name = name;
    }
    public String getDisplayName(){
        return DisplayName;
    }
    public MotionType getType(){
        return Type;
    }
    public String getName(){return Name;}

    public abstract void execute(Context ctx, View view);
    public abstract void LOGGER(String displayName);


    //Return features by motion type
    public static EnumSet<GestureFeature> getFeaturesByType (MotionType Type){
        EnumSet<GestureFeature> features = EnumSet.noneOf(GestureFeature.class);//create empty set of features
        for(GestureFeature feature : values()){ //loop through all features, including: VOLUME_UP, VOLUME_DOWN, etc.
            if(feature.getType() == Type){
                features.add(feature);
            }
        }
        return features;
    }
    public static GestureFeature findFeatureByName(String name) {
        for (GestureFeature feature : GestureFeature.values()) {
            if (feature.getName().equals(name)) {
                return feature;
            }
        }
        return null;
    }
}

