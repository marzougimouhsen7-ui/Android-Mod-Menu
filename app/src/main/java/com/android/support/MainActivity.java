package com.android.support;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.Toast;

public class MainActivity extends Activity {

    static {
        System.loadLibrary("MyLibName");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout layout = new FrameLayout(this);
        setContentView(layout);

        try {
            Menu menu = new Menu(this);
            menu.ShowMenu();
            if (menu.rootFrame.getParent() != null) {
                ((android.view.ViewGroup) menu.rootFrame.getParent()).removeView(menu.rootFrame);
            }
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
            );
            params.gravity = Gravity.CENTER;
            layout.addView(menu.rootFrame, params);
        } catch (Throwable e) {
            Toast.makeText(this, "Error: " + e.toString(), Toast.LENGTH_LONG).show();
        }
    }
        }
                
