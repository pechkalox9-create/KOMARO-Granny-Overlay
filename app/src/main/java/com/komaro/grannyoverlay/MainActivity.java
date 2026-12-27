package com.komaro.grannyoverlay;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WindowManager wm;
    private View panel;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(Color.rgb(13, 15, 20));

        TextView title = new TextView(this);
        title.setText("KOMARO  /  GRANNY");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Floating overlay • prototype 0.1.0");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(14);
        sub.setPadding(0, 8, 0, 28);
        root.addView(sub);

        Button launch = new Button(this);
        launch.setText("ЗАПУСТИТЬ ПЛАВАЮЩЕЕ МЕНЮ");
        root.addView(launch);
        launch.setOnClickListener(v -> startOverlay());

        TextView note = new TextView(this);
        note.setText("Переключатели пока демонстрационные: они меняют состояние интерфейса, но не влияют на игру и не показывают реальные ESP-данные.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        note.setPadding(0, 24, 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void startOverlay() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            Toast.makeText(this, "Разреши показ поверх других приложений и нажми кнопку ещё раз", Toast.LENGTH_LONG).show();
            return;
        }
        if (panel != null) {
            Toast.makeText(this, "Меню уже открыто", Toast.LENGTH_SHORT).show();
            return;
        }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        panel = buildPanel();
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = 24; p.y = 140;
        try { wm.addView(panel, p); }
        catch (Exception e) {
            panel = null;
            Toast.makeText(this, "Не удалось открыть overlay: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private View buildPanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 14, 18, 14);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(20, 23, 31));
        bg.setCornerRadius(22);
        bg.setStroke(2, Color.rgb(90, 110, 255));
        box.setBackground(bg);

        TextView head = new TextView(this);
        head.setText("KOMARO  •  GRANNY   [MOVE]");
        head.setTextColor(Color.WHITE);
        head.setTextSize(15);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setPadding(0, 0, 0, 10);
        box.addView(head);

        head.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                WindowManager.LayoutParams lp = (WindowManager.LayoutParams) panel.getLayoutParams();
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = e.getRawX(); downY = e.getRawY(); startX = lp.x; startY = lp.y; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    lp.x = startX + (int)(e.getRawX() - downX);
                    lp.y = startY + (int)(e.getRawY() - downY);
                    wm.updateViewLayout(panel, lp); return true;
                }
                return true;
            }
        });

        addToggle(box, "ESP ITEMS");
        addToggle(box, "ESP GRANNY");
        addToggle(box, "ESP GRANDPA");
        addToggle(box, "NIGHT MODE");

        Button close = new Button(this);
        close.setText("ЗАКРЫТЬ");
        box.addView(close);
        close.setOnClickListener(v -> {
            if (panel != null) { wm.removeView(panel); panel = null; }
        });
        return box;
    }

    private void addToggle(LinearLayout parent, String label) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(Color.WHITE);
        sw.setTextSize(13);
        sw.setPadding(0, 5, 0, 5);
        sw.setOnCheckedChangeListener((button, checked) ->
                Toast.makeText(this, label + (checked ? " ON (demo)" : " OFF"), Toast.LENGTH_SHORT).show());
        parent.addView(sw);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (panel != null && wm != null) {
            try { wm.removeView(panel); } catch (Exception ignored) {}
            panel = null;
        }
    }
}
