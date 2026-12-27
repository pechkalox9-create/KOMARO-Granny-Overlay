package com.komaro.grannyoverlay;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
    private DemoSceneView scene;
    private boolean showItems = true, showGranny = true, showGrandpa = true, nightMode = true, showLines = true, showNames = true;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(40), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(13, 15, 20));

        TextView title = new TextView(this);
        title.setText("KOMARO  /  GRANNY");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Overlay + ESP visualizer • 0.2.0");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(14);
        sub.setPadding(0, dp(8), 0, dp(24));
        root.addView(sub);

        Button launch = new Button(this);
        launch.setText("ЗАПУСТИТЬ ПЛАВАЮЩЕЕ МЕНЮ");
        root.addView(launch);
        launch.setOnClickListener(v -> startOverlay());

        TextView note = new TextView(this);
        note.setText("Визуализатор работает на тестовой сцене с условными объектами. Он не считывает данные Granny.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        note.setPadding(0, dp(20), 0, 0);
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
        p.x = dp(18); p.y = dp(110);
        try { wm.addView(panel, p); }
        catch (Exception e) {
            panel = null;
            Toast.makeText(this, "Не удалось открыть overlay: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private View buildPanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(20, 23, 31));
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(2), Color.rgb(90, 110, 255));
        box.setBackground(bg);

        TextView head = new TextView(this);
        head.setText("KOMARO  •  GRANNY   [MOVE]");
        head.setTextColor(Color.WHITE);
        head.setTextSize(14);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setPadding(0, 0, 0, dp(8));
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

        TextView previewTitle = new TextView(this);
        previewTitle.setText("LIVE PREVIEW  /  TEST MAP");
        previewTitle.setTextColor(Color.rgb(160, 170, 255));
        previewTitle.setTextSize(10);
        previewTitle.setTypeface(Typeface.DEFAULT_BOLD);
        previewTitle.setPadding(0, dp(2), 0, dp(6));
        box.addView(previewTitle);

        scene = new DemoSceneView();
        box.addView(scene, new LinearLayout.LayoutParams(dp(280), dp(190)));

        addToggle(box, "ESP ITEMS", showItems, checked -> { showItems = checked; scene.invalidate(); });
        addToggle(box, "ESP GRANNY", showGranny, checked -> { showGranny = checked; scene.invalidate(); });
        addToggle(box, "ESP GRANDPA", showGrandpa, checked -> { showGrandpa = checked; scene.invalidate(); });
        addToggle(box, "ESP LINES", showLines, checked -> { showLines = checked; scene.invalidate(); });
        addToggle(box, "ESP NAMES", showNames, checked -> { showNames = checked; scene.invalidate(); });
        addToggle(box, "NIGHT MODE", nightMode, checked -> { nightMode = checked; scene.invalidate(); });

        Button close = new Button(this);
        close.setText("ЗАКРЫТЬ");
        box.addView(close);
        close.setOnClickListener(v -> {
            if (panel != null) { wm.removeView(panel); panel = null; scene = null; }
        });
        return box;
    }

    private interface ToggleChanged { void onChanged(boolean checked); }

    private void addToggle(LinearLayout parent, String label, boolean initial, ToggleChanged changed) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(Color.WHITE);
        sw.setTextSize(12);
        sw.setPadding(0, dp(3), 0, dp(3));
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((button, checked) -> changed.onChanged(checked));
        parent.addView(sw);
    }

    private class DemoSceneView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        DemoSceneView() { super(MainActivity.this); }

        private void line(Canvas c, float x1, float y1, float x2, float y2, int color, float width) {
            p.setColor(color); p.setStrokeWidth(width); p.setStyle(Paint.Style.STROKE);
            c.drawLine(x1, y1, x2, y2, p);
        }

        private void entity(Canvas c, float x, float y, float w, float h, int color, String name, String distance) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); p.setColor(color);
            c.drawRoundRect(x, y, x + w, y + h, dp(5), dp(5), p);
            p.setStyle(Paint.Style.FILL);
            if (showNames) {
                p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(dp(10));
                p.setColor(color); c.drawText(name, x, y - dp(5), p);
            }
            p.setTypeface(Typeface.DEFAULT); p.setTextSize(dp(9));
            c.drawText(distance, x, y + h + dp(12), p);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            p.setStyle(Paint.Style.FILL);
            p.setColor(nightMode ? Color.rgb(9, 13, 22) : Color.rgb(55, 62, 67));
            canvas.drawRoundRect(0, 0, w, h, dp(9), dp(9), p);
            int grid = nightMode ? Color.rgb(28, 38, 55) : Color.rgb(83, 94, 94);
            for (int x = 0; x < w; x += dp(28)) line(canvas, x, 0, x, h, grid, 1);
            for (int y = 0; y < h; y += dp(28)) line(canvas, 0, y, w, y, grid, 1);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2));
            p.setColor(nightMode ? Color.rgb(70, 90, 120) : Color.LTGRAY);
            canvas.drawRect(dp(18), dp(18), w - dp(18), h - dp(18), p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); p.setTextSize(dp(9));
            canvas.drawText("SIMULATED SCENE • NOT GAME DATA", dp(8), h - dp(7), p);

            if (showLines) {
                float originX = w * .50f, originY = h * .91f;
                if (showGranny) line(canvas, originX, originY, w * .245f, h * .42f, Color.rgb(255, 82, 105), dp(1.5f));
                if (showGrandpa) line(canvas, originX, originY, w * .715f, h * .395f, Color.rgb(255, 174, 66), dp(1.5f));
                if (showItems) {
                    line(canvas, originX, originY, w * .44f, h * .725f, Color.rgb(72, 220, 150), dp(1.2f));
                    line(canvas, originX, originY, w * .78f, h * .745f, Color.rgb(72, 220, 150), dp(1.2f));
                }
            }
            if (showGranny) entity(canvas, w * .12f, h * .22f, w * .25f, h * .40f,
                    Color.rgb(255, 82, 105), "GRANNY", "12 m");
            if (showGrandpa) entity(canvas, w * .60f, h * .18f, w * .23f, h * .43f,
                    Color.rgb(255, 174, 66), "GRANDPA", "18 m");
            if (showItems) {
                entity(canvas, w * .38f, h * .66f, w * .12f, h * .13f,
                        Color.rgb(72, 220, 150), "KEY", "4 m");
                entity(canvas, w * .72f, h * .68f, w * .12f, h * .13f,
                        Color.rgb(72, 220, 150), "HAMMER", "7 m");
            }
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (panel != null && wm != null) {
            try { wm.removeView(panel); } catch (Exception ignored) {}
            panel = null;
        }
    }
}
