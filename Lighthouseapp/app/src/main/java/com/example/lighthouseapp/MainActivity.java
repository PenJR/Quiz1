package com.example.lighthouseapp;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;

import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    Button cycleButton, changeButton;
    RelativeLayout bgElementTop, bgElementDown;

    boolean isCycling = false;
    int colorIndex = 0;
    Timer timer;

    int[] colorsTop = {Color.RED, Color.YELLOW, Color.GREEN, Color.YELLOW};
    int[] colorsDown = {Color.GREEN, Color.YELLOW, Color.RED, Color.YELLOW};
    int[] delays = {2000, 1000, 2000, 1000}; // red=2s, yellow=1s, green=2s, yellow=1s

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bgElementTop = findViewById(R.id.layoutUP);
        bgElementTop.setBackgroundColor(Color.RED);

        bgElementDown = findViewById(R.id.layoutDOWN);
        bgElementDown.setBackgroundColor(Color.GREEN);

        cycleButton = findViewById(R.id.cyclebutton);
        changeButton = findViewById(R.id.changebutton);

        setupCycleButton();
        setupChangeButton();
    }

    private void setupChangeButton() {
        changeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int topColor = ((ColorDrawable) bgElementTop.getBackground()).getColor();
                int downColor = ((ColorDrawable) bgElementDown.getBackground()).getColor();

                // If Red/Green → switch to Yellow/Yellow
                if (topColor == Color.RED && downColor == Color.GREEN) {
                    bgElementTop.setBackgroundColor(Color.YELLOW);
                    bgElementDown.setBackgroundColor(Color.YELLOW);
                }
                // If Green/Red → switch to Yellow/Yellow
                else if (topColor == Color.GREEN && downColor == Color.RED) {
                    bgElementTop.setBackgroundColor(Color.YELLOW);
                    bgElementDown.setBackgroundColor(Color.YELLOW);
                }
                // If Yellow/Yellow → toggle depending on previous state
                else {
                    if (downColor == Color.YELLOW) {
                        if (topColor == Color.YELLOW) {
                            // Check last state (simple toggle)
                            if (bgElementDown.getTag() != null && bgElementDown.getTag().equals("red")) {
                                bgElementTop.setBackgroundColor(Color.RED);
                                bgElementDown.setBackgroundColor(Color.GREEN);
                                bgElementDown.setTag("green");
                            } else {
                                bgElementTop.setBackgroundColor(Color.GREEN);
                                bgElementDown.setBackgroundColor(Color.RED);
                                bgElementDown.setTag("red");
                            }
                        }
                    }
                }
            }
        });
    }

    private void setupCycleButton() {
        cycleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isCycling) {
                    colorIndex = 0;
                    startCycle();
                    cycleButton.setText("Stop!");
                    isCycling = true;
                } else {
                    stopCycle();
                    cycleButton.setText("Start!");
                    isCycling = false;
                }
            }
        });
    }

    private void startCycle() {
        timer = new Timer();
        scheduleNextStep();
    }

    private void scheduleNextStep() {
        int delay = delays[colorIndex];

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Change colors
                        bgElementTop.setBackgroundColor(colorsTop[colorIndex]);
                        bgElementDown.setBackgroundColor(colorsDown[colorIndex]);

                        // Move to next
                        colorIndex++;
                        if (colorIndex >= colorsTop.length) {
                            colorIndex = 0;
                        }

                        // Schedule next step with the new delay
                        scheduleNextStep();
                    }
                });
            }
        }, delay);
    }

    private void stopCycle() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}

