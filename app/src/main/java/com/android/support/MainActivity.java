package com.android.support;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String CHANNEL_ID = "mod_menu_channel";
    private static final int NOTIF_ID = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#80000000")));
        }

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
        }
        showQuickNotification();

        final SharedPreferences prefs = getSharedPreferences("ModMenuPrefs", MODE_PRIVATE);

        FrameLayout root = new FrameLayout(this);
        root.setOnClickListener(v -> moveTaskToBack(true));
        setContentView(root);

        LinearLayout menuLayout = new LinearLayout(this);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#F21C2431"));
        menuLayout.setPadding(24, 24, 24, 24);
        menuLayout.setClickable(true);

        TextView title = new TextView(this);
        title.setText("LGL MOD MENU");
        title.setTextColor(Color.parseColor("#4FC3F7"));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        menuLayout.addView(title);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        Switch aimSwitch = new Switch(this);
        aimSwitch.setText("Aim Bot");
        aimSwitch.setTextColor(Color.WHITE);
        aimSwitch.setTextSize(17);
        aimSwitch.setTypeface(Typeface.DEFAULT_BOLD);
        aimSwitch.setPadding(10, 15, 10, 10);
        aimSwitch.setChecked(prefs.getBoolean("aim_enabled", false));
        aimSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("aim_enabled", isChecked).apply();
            Toast.makeText(MainActivity.this, "Aim Bot: " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
        });
        itemsContainer.addView(aimSwitch);

        int savedPercent = prefs.getInt("head_percent", 100);
        final TextView percentLabel = new TextView(this);
        percentLabel.setText("Head : " + savedPercent + "%");
        percentLabel.setTextColor(Color.parseColor("#81D4FA"));
        percentLabel.setTextSize(15);
        percentLabel.setPadding(10, 5, 10, 10);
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
        presetsRow.setGravity(Gravity.CENTER);
        presetsRow.setPadding(0, 10, 0, 20);

        int[] presets = {50, 70, 100};
        for (final int val : presets) {
            Button btn = new Button(this);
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
            Switch sw = new Switch(this);
            sw.setText(feat);
            sw.setTextColor(Color.WHITE);
            sw.setTextSize(15);
            sw.setPadding(10, 15, 10, 15);
            sw.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(MainActivity.this, feat + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show()
            );
            itemsContainer.addView(sw);
        }

        scrollView.addView(itemsContainer);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 580);
        menuLayout.addView(scrollView, scrollParams);

        Button hideBtn = new Button(this);
        hideBtn.setText("HIDE (العودة للتطبيق)");
        hideBtn.setTextColor(Color.WHITE);
        hideBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        hideBtn.setOnClickListener(v -> moveTaskToBack(true));
        menuLayout.addView(hideBtn);

        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(780, FrameLayout.LayoutParams.WRAP_CONTENT);
        menuParams.gravity = Gravity.CENTER;
        root.addView(menuLayout, menuParams);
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

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, openIntent, flags);

        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);

        Notification notif = builder
                .setSmallIcon(android.R.drawable.ic_menu_manage)
                .setContentTitle("LGL Mod Menu جاهز")
                .setContentText("اضغط هنا لفتح القائمة فوق أي تطبيق")
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();

        nm.notify(NOTIF_ID, notif);
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }
    }
            
