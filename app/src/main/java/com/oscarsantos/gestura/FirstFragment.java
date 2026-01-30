package com.oscarsantos.gestura;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import static com.oscarsantos.gestura.GestureFeature.MotionType.CLOCKWISE;
import static com.oscarsantos.gestura.GestureFeature.MotionType.COUNTER_CLOCKWISE;
import static com.oscarsantos.gestura.GestureFeature.MotionType.SHAKE;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.oscarsantos.gestura.databinding.FragmentFirstBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private static final String SHARED_PREF = "GESTURE_PREFERENCES";
    private Button volumeDownBtn;
    private Button volumeUpBtn;
    private Button previousSongBtn;
    private Button nextSongBtn;
    private Button pausePlayBtn;
    private Button cameraBtn;
    private GestureManager manager;


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        manager = new GestureManager(view.getContext());
        initButtons(view);
        loadPreferences();
        Listeners();

//        binding.buttonFirst.setOnClickListener(v ->
//                NavHostFragment.findNavController(FirstFragment.this)
//                        .navigate(R.id.action_FirstFragment_to_SecondFragment)
//        );

    }

    private void Listeners() {
        volumeDownBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "volumeDownBtn clicked");
            manager.onCounterClockwisePress(volumeDownBtn);
        });
        volumeUpBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "volumeUpBtn clicked");
            manager.onClockWisePress(volumeUpBtn);
        });

        previousSongBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "previousSongBtn clicked");
            manager.onCounterClockwisePress(previousSongBtn);
        });
        nextSongBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "nextSongBtn clicked");
            manager.onClockWisePress(nextSongBtn);
        });

        pausePlayBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "pausePlayBtn clicked");
            manager.onShakePress(pausePlayBtn);
        });
        cameraBtn.setOnClickListener(v -> {
            Log.d("FirstFragment", "cameraBtn clicked");
            manager.onShakePress(cameraBtn);
        });

        //todo: add a enable/disable change listner for save preference
    }

    public void initButtons(View view) {
        volumeUpBtn = view.findViewById(R.id.volumeUpBtn);
        volumeDownBtn = view.findViewById(R.id.volumeDownBtn);
        previousSongBtn = view.findViewById(R.id.previousSongBtn);
        nextSongBtn = view.findViewById(R.id.nextSongBtn);
        pausePlayBtn = view.findViewById(R.id.pausePlayBtn);
        cameraBtn = view.findViewById(R.id.cameraBtn);

        manager.initBtnArray(volumeUpBtn, "VOLUME_UP", CLOCKWISE);
        manager.initBtnArray(volumeDownBtn, "VOLUME_DOWN", COUNTER_CLOCKWISE);
        manager.initBtnArray(previousSongBtn, "PREVIOUS_SONG", COUNTER_CLOCKWISE);
        manager.initBtnArray(nextSongBtn, "NEXT_SONG", CLOCKWISE);
        manager.initBtnArray(pausePlayBtn, "PAUSE_PLAY", SHAKE);
        manager.initBtnArray(cameraBtn, "CAMERA", SHAKE);

    }

    public void loadPreferences() {
        SharedPreferences shared = getActivity().getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE);
        if (shared != null) {
            for(Map.Entry<Button, String> entry : GestureManager.getButton_arr().entrySet()) {
                Button btn = entry.getKey();
                boolean isActive = shared.getBoolean(entry.getValue(), false);
                manager.setButtonState(btn, isActive);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}