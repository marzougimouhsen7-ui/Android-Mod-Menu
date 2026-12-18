package com.android.support;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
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

public class MainActivity extends Activity {

    private static final String CHANNEL_ID = "mod_menu_channel";
    private static final int NOTIF_ID = 1001;
    private static boolean isFloatingAdded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "يرجى تفعيل الظهور فوق التطبيقات الأخرى", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 1234);
            finish();
            return;
        }

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
        }
        showQuickNotification();

        if (isFloatingAdded) {
            finish();
            return;
        }

        final WindowManager wm = (WindowManager) getApplicationContext().getSystemService(WINDOW_SERVICE);
        int layoutFlag = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                780,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;

        final SharedPreferences prefs = getSharedPreferences("ModMenuPrefs", MODE_PRIVATE);

        final LinearLayout menuLayout = new LinearLayout(getApplicationContext());
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#F21C2431"));
        menuLayout.setPadding(24, 24, 24, 24);

        final Button floatingIcon = new Button(getApplicationContext());
        floatingIcon.setText("MOD");
        floatingIcon.setTextColor(Color.WHITE);
        floatingIcon.setBackgroundColor(Color.parseColor("#1E88E5"));
        floatingIcon.setVisibility(View.GONE);

        TextView title = new TextView(getApplicationContext());
        title.setText("LGL MOD MENU (اسحب للتحريك)");
        title.setTextColor(Color.parseColor("#4FC3F7"));
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        menuLayout.addView(title);

        title.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        wm.updateViewLayout(menuLayout, params);
                        return true;
                }
                return false;
            }
        });

        ScrollView scrollView = new ScrollView(getApplicationContext());
        LinearLayout itemsContainer = new LinearLayout(getApplicationContext());
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        Switch aimSwitch = new Switch(getApplicationContext());
        aimSwitch.setText("Aim Bot");
        aimSwitch.setTextColor(Color.WHITE);
        aimSwitch.setTextSize(17);
        aimSwitch.setTypeface(Typeface.DEFAULT_BOLD);
        aimSwitch.setPadding(10, 15, 10, 10);
        aimSwitch.setChecked(prefs.getBoolean("aim_enabled", false));
        aimSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("aim_enabled", isChecked).apply();
            Toast.makeText(getApplicationContext(), "Aim Bot: " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
        });
        itemsContainer.addView(aimSwitch);

        int savedPercent = prefs.getInt("head_percent", 100);
        final TextView percentLabel = new TextView(getApplicationContext());
        percentLabel.setText("Head : " + savedPercent + "%");
        percentLabel.setTextColor(Color.parseColor("#81D4FA"));
        percentLabel.setTextSize(15);
        percentLabel.setPadding(10, 5, 10, 10);
        itemsContainer.addView(percentLabel);

        final SeekBar seekBar = new SeekBar(getApplicationContext());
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

        LinearLayout presetsRow = new LinearLayout(getApplicationContext());
        presetsRow.setOrientation(LinearLayout.HORIZONTAL);
        presetsRow.setGravity(Gravity.CENTER);
        presetsRow.setPadding(0, 10, 0, 20);

        int[] presets = {50, 70, 100};
        for (final int val : presets) {
            Button btn = new Button(getApplicationContext());
            btn.setText(val + "%");
            btn.setTextColor(Color.WHITE);
            btn.setBackgroundColor(Color.parseColor("#2E3B4E"));
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            btnParams.setMargins(6, 0, 6, 0);
            btn.setOnClickListener(v -> seekBar.setProgress(val));
            presetsRow.addView(btn, btnParams);
        }
        itemsContainer.addView(presetsRow);

        String[] features = {"Feature 1 (Toggle)", "Feature 2 (Speed)", "Feature 3 (God Mode)"};
        for (final String feat : features) {
            Switch sw = new Switch(getApplicationContext());
            sw.setText(feat);
            sw.setTextColor(Color.WHITE);
            sw.setTextSize(15);
            sw.setPadding(10, 15, 10, 15);
            sw.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(getApplicationContext(), feat + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show()
            );
            itemsContainer.addView(sw);
        }

        scrollView.addView(itemsContainer);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 580);
        menuLayout.addView(scrollView, scrollParams);

        Button hideBtn = new Button(getApplicationContext());
        hideBtn.setText("HIDE (تصغير لأيقونة)");
        hideBtn.setTextColor(Color.WHITE);
        hideBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        hideBtn.setOnClickListener(v -> {
            menuLayout.setVisibility(View.GONE);
            floatingIcon.setVisibility(View.VISIBLE);
        });
        menuLayout.addView(hideBtn);

        floatingIcon.setOnClickListener(v -> {
            floatingIcon.setVisibility(View.GONE);
            menuLayout.setVisibility(View.VISIBLE);
        });

        WindowManager.LayoutParams iconParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        iconParams.gravity = Gravity.TOP | Gravity.START;
        iconParams.x = 50;
        iconParams.y = 200;

        wm.addView(menuLayout, params);
        wm.addView(floatingIcon, iconParams);
        isFloatingAdded = true;

        finish();
    }

    private void showQuickNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Mod Menu Quick Access", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(channel);
        }

        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            
