package com.android.support;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class Launcher extends Service {

    private WindowManager windowManager;
    private LinearLayout rootContainer;
    private LinearLayout menuLayout;
    private Button openIcon;
    private WindowManager.LayoutParams params;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
            final SharedPreferences prefs = getSharedPreferences("ModMenuPrefs", MODE_PRIVATE);

            int layoutFlag = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;

            params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    layoutFlag,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT
            );
            params.gravity = Gravity.TOP | Gravity.LEFT;
            params.x = 50;
            params.y = 150;

            rootContainer = new LinearLayout(this);
            rootContainer.setOrientation(LinearLayout.VERTICAL);

            openIcon = new Button(this);
            openIcon.setText("MOD");
            openIcon.setTextColor(Color.WHITE);
            openIcon.setBackgroundColor(Color.parseColor("#1E88E5"));
            rootContainer.addView(openIcon, new LinearLayout.LayoutParams(150, 150));

            menuLayout = new LinearLayout(this);
            menuLayout.setOrientation(LinearLayout.VERTICAL);
            menuLayout.setBackgroundColor(Color.parseColor("#E61C2431"));
            menuLayout.setPadding(24, 24, 24, 24);
            menuLayout.setVisibility(View.GONE);

            TextView title = new TextView(this);
            title.setText("LGL MOD MENU");
            title.setTextColor(Color.parseColor("#4FC3F7"));
            title.setTextSize(18);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setGravity(Gravity.CENTER);
            title.setPadding(0, 0, 0, 15);
            menuLayout.addView(title);

            ScrollView scrollView = new ScrollView(this);
            LinearLayout itemsContainer = new LinearLayout(this);
            itemsContainer.setOrientation(LinearLayout.VERTICAL);

            Switch aimSwitch = new Switch(this);
            aimSwitch.setText("Aim Bot");
            aimSwitch.setTextColor(Color.WHITE);
            aimSwitch.setTextSize(16);
            aimSwitch.setChecked(prefs.getBoolean("aim_enabled", false));
            aimSwitch.setOnCheckedChangeListener((b, isChecked) ->
                prefs.edit().putBoolean("aim_enabled", isChecked).apply()
            );
            itemsContainer.addView(aimSwitch);

            int savedPercent = prefs.getInt("head_percent", 100);
            final TextView percentLabel = new TextView(this);
            percentLabel.setText("Head : " + savedPercent + "%");
            percentLabel.setTextColor(Color.parseColor("#81D4FA"));
            percentLabel.setPadding(0, 10, 0, 5);
            itemsContainer.addView(percentLabel);

            final SeekBar seekBar = new SeekBar(this);
            seekBar.setMax(100);
            seekBar.setProgress(savedPercent);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    percentLabel.setText("Head : " + progress + "%");
                    prefs.edit().putInt("head_percent", progress).apply();
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
            itemsContainer.addView(seekBar);

            LinearLayout presetsRow = new LinearLayout(this);
            presetsRow.setOrientation(LinearLayout.HORIZONTAL);
            int[] presets = {50, 70, 100};
            for (final int val : presets) {
                Button btn = new Button(this);
                btn.setText(val + "%");
                btn.setTextColor(Color.WHITE);
                btn.setBackgroundColor(Color.parseColor("#2E3B4E"));
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                bp.setMargins(4, 8, 4, 8);
                btn.setOnClickListener(v -> seekBar.setProgress(val));
                presetsRow.addView(btn, bp);
            }
            itemsContainer.addView(presetsRow);

            scrollView.addView(itemsContainer);
            menuLayout.addView(scrollView, new LinearLayout.LayoutParams(650, 420));

            LinearLayout bottomRow = new LinearLayout(this);
            bottomRow.setOrientation(LinearLayout.HORIZONTAL);

            Button hideBtn = new Button(this);
            hideBtn.setText("HIDE");
            hideBtn.setTextColor(Color.WHITE);
            hideBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
            hideBtn.setOnClickListener(v -> {
                menuLayout.setVisibility(View.GONE);
                openIcon.setVisibility(View.VISIBLE);
            });

            Button closeBtn = new Button(this);
            closeBtn.setText("EXIT");
            closeBtn.setTextColor(Color.WHITE);
            closeBtn.setBackgroundColor(Color.parseColor("#D32F2F"));
            closeBtn.setOnClickListener(v -> stopSelf());

            LinearLayout.LayoutParams bParam = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            bParam.setMargins(4, 10, 4, 0);
            bottomRow.addView(hideBtn, bParam);
            bottomRow.addView(closeBtn, bParam);
            menuLayout.addView(bottomRow);

            rootContainer.addView(menuLayout);

            openIcon.setOnTouchListener(new View.OnTouchListener() {
                private int initialX, initialY;
                private float initialTouchX, initialTouchY;
                private boolean isClick;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialX = params.x;
                            initialY = params.y;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            isClick = true;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int dx = (int) (event.getRawX() - initialTouchX);
                            int dy = (int) (event.getRawY() - initialTouchY);
                            if (Math.abs(dx) > 10 || Math.abs(dy) > 10) isClick = false;
                            params.x = initialX + dx;
                            params.y = initialY + dy;
                            windowManager.updateViewLayout(rootContainer, params);
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (isClick) {
                                openIcon.setVisibility(View.GONE);
                                menuLayout.setVisibility(View.VISIBLE);
                            }
                            return true;
                    }
                    return false;
                }
            });

            windowManager.addView(rootContainer, params);
        } catch (Throwable e) {
            Toast.makeText(this, "Android Go Overlay Blocked: " + e.getMessage(), Toast.LENGTH_LONG).show();
            stopSelf();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (rootContainer != null && windowManager != null) {
            try {
                windowManager.removeView(rootContainer);
            } catch (Throwable ignored) {}
        }
    }
}
