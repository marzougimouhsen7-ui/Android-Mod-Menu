package com.android.support;

import android.app.Activity;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.Toast;

public class MainActivity extends Activity {

    private boolean isMenuStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout layout = new FrameLayout(this);
        setContentView(layout);
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!isMenuStarted) {
            isMenuStarted = true;
            try {
                Main.StartWithoutPermission(this);
            } catch (Throwable e) {
                Toast.makeText(this, "Error: " + e.toString(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
