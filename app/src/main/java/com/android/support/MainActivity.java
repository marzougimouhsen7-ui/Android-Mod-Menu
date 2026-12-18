package com.android.support;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        final SharedPreferences prefs = getSharedPreferences("ModMenuPrefs", MODE_PRIVATE);

        LinearLayout menuLayout = new LinearLayout(this);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#F21C2431"));
        menuLayout.setPadding(20, 20, 20, 20);

        TextView title = new TextView(this);
        title.setText("LGL MOD MENU");
        title.setTextColor(Color.parseColor("#4FC3F7"));
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 12);
        menuLayout.addView(title);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        Switch aimSwitch = new Switch(this);
        aimSwitch.setText("Aim Bot");
        aimSwitch.setTextColor(Color.WHITE);
        aimSwitch.setTextSize(15);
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
        percentLabel.setTextSize(14);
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

        String[] features = {"Feature 1 (Toggle)", "Feature 2 (Speed)", "Feature 3 (God Mode)"};
        for (final String feat : features) {
            Switch sw = new Switch(this);
            sw.setText(feat);
            sw.setTextColor(Color.WHITE);
            sw.setTextSize(14);
            sw.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(MainActivity.this, feat + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show()
            );
            itemsContainer.addView(sw);
        }

        scrollView.addView(itemsContainer);
        menuLayout.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));

        Button floatBtn = new Button(this);
        floatBtn.setText("تصغير فوق الشاشة (PiP)");
        floatBtn.setTextColor(Color.WHITE);
        floatBtn.setBackgroundColor(Color.parseColor("#1E88E5"));
        floatBtn.setOnClickListener(v -> enterFloatingMode());
        menuLayout.addView(floatBtn);

        setContentView(menuLayout);
    }

    private void enterFloatingMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                PictureInPictureParams params = new PictureInPictureParams.Builder()
                        .setAspectRatio(new Rational(3, 4))
                        .build();
                enterPictureInPictureMode(params);
            } catch (Exception e) {
                Toast.makeText(this, "وضع PiP غير مدعوم: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        enterFloatingMode();
    }
            }
            
