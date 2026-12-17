package com.android.support;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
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

        final SharedPreferences prefs = getSharedPreferences("ModMenuPrefs", MODE_PRIVATE);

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

        ScrollView scrollView = new ScrollView(this);
        LinearLayout itemsContainer = new LinearLayout(this);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);

        // 1. زر التفعيل الرئيسي مع حفظ الحالة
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

        // 2. نص عرض النسبة المئوية
        int savedPercent = prefs.getInt("head_percent", 100);
        final TextView percentLabel = new TextView(this);
        percentLabel.setText("Head : " + savedPercent + "%");
        percentLabel.setTextColor(Color.parseColor("#81D4FA"));
        percentLabel.setTextSize(15);
        percentLabel.setPadding(10, 5, 10, 10);
        itemsContainer.addView(percentLabel);

        // 3. شريط التمرير (Slider) من 0 إلى 100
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

        // 4. أزرار النسب السريعة [50%] [70%] [100%]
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

        // بقية الأزرار التجريبية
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
                LinearLayout.LayoutParams.MATCH_PARENT, 600);
        menuLayout.addView(scrollView, scrollParams);

        // زر تصغير القائمة إلى أيقونة MOD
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

        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(780, FrameLayout.LayoutParams.WRAP_CONTENT);
        menuParams.gravity = Gravity.CENTER;
        root.addView(menuLayout, menuParams);
    }

    // إبقاء التطبيق مفتوحاً في الخلفية عند الضغط على زر الرجوع في الهاتف
    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }
                                    }
            
