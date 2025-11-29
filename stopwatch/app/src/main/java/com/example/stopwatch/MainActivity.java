package com.example.stopwatch;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    TextView tvTimer;
    Button btnStart, btnPause, btnReset;
    Handler handler = new Handler();

    long milliseconds = 0;
    boolean isRunning = false;

    // Naya Variable: Rotation se pehle ki haalat yaad rakhne ke liye
    private boolean wasRunning;

    // Keys for saving state
    private static final String MILLIS_KEY = "milliseconds";
    private static final String RUNNING_KEY = "isRunning";
    private static final String WAS_RUNNING_KEY = "wasRunning";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);

        // === STATE RESTORATION CODE ===
        if (savedInstanceState != null) {
            // Pichli values Bundle se nikal rahe hain
            milliseconds = savedInstanceState.getLong(MILLIS_KEY);
            isRunning = savedInstanceState.getBoolean(RUNNING_KEY);
            wasRunning = savedInstanceState.getBoolean(WAS_RUNNING_KEY);

            // Time ko foran display par restore karein
            long seconds = milliseconds / 1000;
            long minutes = seconds / 60;
            long nanoFake = milliseconds % 1000;
            long sec = seconds % 60;
            tvTimer.setText(String.format("%02d:%02d:%03d", minutes, sec, nanoFake));
        }
        handler.post(runnable);

        // Button Listeners
        btnStart.setOnClickListener(v -> isRunning = true);
        btnPause.setOnClickListener(v -> isRunning = false);
        btnReset.setOnClickListener(v -> {
            isRunning = false;
            milliseconds = 0;
            tvTimer.setText("00:00:000");
        });
    }
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Current values Bundle mein daal dein
        outState.putLong(MILLIS_KEY, milliseconds);
        outState.putBoolean(RUNNING_KEY, isRunning);
        outState.putBoolean(WAS_RUNNING_KEY, wasRunning);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Agar app chal rahi thi toh yaad rakho aur rok do
        wasRunning = isRunning;
        isRunning = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Jab app wapas aayi toh agar pehle chal rahi thi toh dobara chala do
        if (wasRunning) {
            isRunning = true;
        }
    }

    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                milliseconds += 10;
                long seconds = milliseconds / 1000;
                long minutes = seconds / 60;

                long nanoFake = milliseconds % 1000;
                long sec = seconds % 60;

                tvTimer.setText(String.format("%02d:%02d:%03d", minutes, sec, nanoFake));
            }
            // 10 milliseconds ke baad dobara run ho
            handler.postDelayed(this, 10);
        }
    };
}