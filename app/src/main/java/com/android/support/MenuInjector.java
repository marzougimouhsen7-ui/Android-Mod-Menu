package com.android.support;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MenuInjector {

    public static void start(final Activity activity) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> showFloatingIcon(activity), 2000);
    }

    private static void showFloatingIcon(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        final View rootView = activity.getWindow().getDecorView().getRootView();
        final SharedPreferences prefs = activity.getSharedPreferences("ModMenuPrefs", Context.MODE_PRIVATE);

        final Button iconBtn = new Button(activity);
        iconBtn.setText("MOD");
        iconBtn.setTextColor(Color.WHITE);
        iconBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        iconBtn.setPadding(20, 10, 20, 10);

        final PopupWindow iconPopup = new PopupWindow(iconBtn,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                false);
        iconPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        LinearLayout menuLayout = new LinearLayout(activity);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#F21C2431"));
        menuLayout.setPadding(24, 24, 24, 24);

        TextView title = new TextView(activity);
        title.setText("LGL MOD MENU");
        title.setTextColor(Color.parseColor("#4FC3F7"));
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 15);
        menuLayout.addView(title);

        ScrollView scrollView = new ScrollView(activity);
        LinearLayout itemsContainer = new LinearLayout(activity);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        Switch aimSwitch = new Switch(activity);
        aimSwitch.setText("Aim Bot");
        aimSwitch.setTextColor(Color.WHITE);
        aimSwitch.setTextSize(16);
        aimSwitch.setChecked(prefs.getBoolean("aim_enabled", false));
        aimSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("aim_enabled", isChecked).apply();
            Toast.makeText(activity, "Aim Bot: " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
        });
        itemsContainer.addView(aimSwitch);

        int savedPercent = prefs.getInt("head_percent", 100);
        final TextView percentLabel = new TextView(activity);
        percentLabel.setText("Head : " + savedPercent + "%");
        percentLabel.setTextColor(Color.parseColor("#81D4FA"));
        percentLabel.setTextSize(15);
        itemsContainer.addView(percentLabel);

        final SeekBar seekBar = new SeekBar(activity);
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

        String[] features = {"Feature 1 (Toggle)", "Feature 2 (Speed)", "Feature 3 (God Mode)"};
        for (final String feat : features) {
            Switch sw = new Switch(activity);
            sw.setText(feat);
            sw.setTextColor(Color.WHITE);
            sw.setTextSize(15);
            sw.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(activity, feat + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show()
            );
            itemsContainer.addView(sw);
        }

        scrollView.addView(itemsContainer);
        menuLayout.addView(scrollView, new LinearLayout.LayoutParams(680, 450));

        Button hideBtn = new Button(activity);
        hideBtn.setText("HIDE");
        hideBtn.setTextColor(Color.WHITE);
        hideBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        menuLayout.addView(hideBtn);

        final PopupWindow menuPopup = new PopupWindow(menuLayout,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true);
        menuPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        iconBtn.setOnClickListener(v -> {
            iconPopup.dismiss();
            menuPopup.showAtLocation(rootView, Gravity.CENTER, 0, 0);
        });

        hideBtn.setOnClickListener(v -> {
            menuPopup.dismiss();
            iconPopup.showAtLocation(rootView, Gravity.TOP | Gravity.START, 40, 150);
        });

        iconPopup.showAtLocation(rootView, Gravity.TOP | Gravity.START, 40, 150);
    }
  }
