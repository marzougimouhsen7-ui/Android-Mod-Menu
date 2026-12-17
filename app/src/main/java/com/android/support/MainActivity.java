package com.android.support;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private LinearLayout menuLayout;
    private Button openIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#121212"));
        setContentView(root);

        // أيقونة فتح القائمة العائمة
        openIcon = new Button(this);
        openIcon.setText("MOD");
        openIcon.setTextColor(Color.WHITE);
        openIcon.setBackgroundColor(Color.parseColor("#1E88E5"));
        openIcon.setVisibility(View.GONE);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(160, 160);
        iconParams.gravity = Gravity.TOP | Gravity.LEFT;
        iconParams.setMargins(40, 100, 0, 0);
        root.addView(openIcon, iconParams);

        // نافذة القائمة الرئيسية
        menuLayout = new LinearLayout(this);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setBackgroundColor(Color.parseColor("#E61C2431"));
        menuLayout.setPadding(24, 24, 24, 24);

        // عنوان القائمة
        TextView title = new TextView(this);
        title.setText("LGL MOD MENU");
        title.setTextColor(Color.parseColor("#4FC3F7"));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        menuLayout.addView(title);

        // حاوية الخيارات القابلة للتمرير
        ScrollView scrollView = new ScrollView(this);
        LinearLayout itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        // إضافة أزرار تجريبية (Switches)
        String[] features = {"Feature 1 (Toggle)", "Feature 2 (Speed)", "Feature 3 (God Mode)", "Feature 4 (ESP)"};
        for (final String feat : features) {
            Switch sw = new Switch(this);
            sw.setText(feat);
            sw.setTextColor(Color.WHITE);
            sw.setTextSize(16);
            sw.setPadding(10, 20, 10, 20);
            sw.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(MainActivity.this, feat + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show()
            );
            itemsContainer.addView(sw);
        }

        // شريط تمرير (SeekBar)
        final TextView seekLabel = new TextView(this);
        seekLabel.setText("Multiplier Value: 1x");
        seekLabel.setTextColor(Color.LTGRAY);
        seekLabel.setPadding(10, 20, 10, 5);
        itemsContainer.addView(seekLabel);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(50);
        seekBar.setProgress(1);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                seekLabel.setText("Multiplier Value: " + progress + "x");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        itemsContainer.addView(seekBar);

        scrollView.addView(itemsContainer);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 550);
        menuLayout.addView(scrollView, scrollParams);

        // زر تصغير القائمة إلى أيقونة
        Button hideBtn = new Button(this);
        hideBtn.setText("HIDE / MINIMIZE");
        hideBtn.setTextColor(Color.WHITE);
        hideBtn.setBackgroundColor(Color.parseColor("#D32F2F"));
        hideBtn.setOnClickListener(v -> {
            menuLayout.setVisibility(View.GONE);
            openIcon.setVisibility(View.VISIBLE);
        });
        menuLayout.addView(hideBtn);

        openIcon.setOnClickListener(v -> {
            openIcon.setVisibility(View.GONE);
            menuLayout.setVisibility(View.VISIBLE);
        });

        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(750, FrameLayout.LayoutParams.WRAP_CONTENT);
        menuParams.gravity = Gravity.CENTER;
        root.addView(menuLayout, menuParams);
    }
            }
        
