package com.example.vcam;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;

public class MainActivity extends Activity {
    private static final int STORAGE_REQUEST = 1;
    private static final int BG = Color.rgb(16,21,29);
    private static final int CARD = Color.rgb(25,34,45);
    private static final int BORDER = Color.rgb(48,62,78);
    private static final int TEXT = Color.rgb(237,243,249);
    private static final int MUTED = Color.rgb(163,181,199);
    private static final int ACCENT = Color.rgb(85,214,190);
    private static final int WARN = Color.rgb(249,191,110);
    private final String[] flags = {"disable.jpg","no-silent.jpg","force_show.jpg","private_dir.jpg","no_toast.jpg"};
    private final Switch[] switches = new Switch[flags.length];
    private boolean syncing;
    private TextView status, videoStatus, imageStatus, accessButton;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = column();
        page.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(page);
        add(page, text("V C A M   /   L A B", 12, ACCENT, true), 0);
        add(page, text("Camera workspace", 30, TEXT, true), 8);
        add(page, text("Local media and module configuration", 14, MUTED, false), 6);

        LinearLayout overview = card();
        add(page, overview, 22);
        add(overview, text("CONFIGURATION STATUS", 11, MUTED, true), 0);
        status = text("", 19, TEXT, true);
        add(overview, status, 8);
        add(overview, text("File settings only. Camera runtime and third-party compatibility are not verified here.", 13, MUTED, false), 8);
        accessButton = action("Refresh storage", true, v -> {
            if (!hasPermission()) requestStorage();
            else sync();
        });
        add(overview, accessButton, 14);

        add(page, text("Media files", 20, TEXT, true), 24);
        LinearLayout media = card();
        add(page, media, 10);
        add(media, text("Shared media directory", 14, TEXT, true), 0);
        add(media, text("DCIM / Camera1", 13, MUTED, false), 4);
        videoStatus = text("", 14, TEXT, false);
        imageStatus = text("", 14, TEXT, false);
        add(media, videoStatus, 16);
        add(media, imageStatus, 8);

        add(page, text("Module preferences", 20, TEXT, true), 24);
        LinearLayout prefs = card();
        add(page, prefs, 10);
        String[] labels = {"Disable module","Play media audio","Show permission warnings","Use private directories","Suppress diagnostic popups"};
        String[] descriptions = {"Request normal camera behavior","Play sound from the selected video","Show storage permission notices","Use app-specific media storage","Reduce existing module notifications"};
        for (int i = 0; i < flags.length; i++) {
            final int index = i;
            if (i > 0) {
                View rule = new View(this);
                rule.setBackgroundColor(BORDER);
                prefs.addView(rule, new LinearLayout.LayoutParams(-1, dp(1)));
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(72));
            row.setPadding(0, dp(9), 0, dp(9));
            LinearLayout copy = column();
            row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
            add(copy, text(labels[i], 15, TEXT, true), 0);
            add(copy, text(descriptions[i], 12, MUTED, false), 4);
            Switch toggle = new Switch(this);
            toggle.setContentDescription(labels[i]);
            toggle.setMinWidth(dp(52));
            toggle.setMinHeight(dp(48));
            row.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
            switches[i] = toggle;
            toggle.setOnCheckedChangeListener((button, checked) -> {
                if (syncing) return;
                if (!hasPermission()) {
                    sync();
                    requestStorage();
                    return;
                }
                if (!ConfigFiles.setFlag(directory(), flags[index], checked)) {
                    Toast.makeText(this, "Could not save setting. Check storage access.", Toast.LENGTH_SHORT).show();
                }
                sync();
            });
            prefs.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        add(page, text("About this build", 20, TEXT, true), 24);
        LinearLayout about = card();
        add(page, about, 10);
        add(about, text("Stability edition  /  4.4", 15, TEXT, true), 0);
        add(about, text("Android " + Build.VERSION.RELEASE + "  ·  API " + Build.VERSION.SDK_INT, 13, MUTED, false), 6);
        add(about, text("Use only in environments where you have permission to test. Stored media is not live camera footage.", 13, MUTED, false), 10);
        add(about, action("Project source", false, v -> open("https://github.com/mhmdwaelanwr/com.example.vcam")), 14);
        add(about, action("Upstream source", false, v -> open("https://github.com/w2016561536/android_virtual_cam")), 8);
        setContentView(scroll);
        sync();
    }

    private void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (RuntimeException error) { Toast.makeText(this, "No browser available", Toast.LENGTH_SHORT).show(); }
    }

    private File directory() {
        return new File(Environment.getExternalStorageDirectory(), "DCIM/Camera1");
    }

    private boolean hasPermission() {
        return Build.VERSION.SDK_INT < 23 ||
                (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                 checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
    }

    private void requestStorage() {
        if (Build.VERSION.SDK_INT >= 23 && !hasPermission())
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_REQUEST);
    }

    @Override protected void onResume() { super.onResume(); if (status != null) sync(); }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == STORAGE_REQUEST) sync();
    }

    private void sync() {
        if (status == null) return;
        boolean allowed = hasPermission();
        File root = directory();
        boolean available = allowed && (root.isDirectory() || root.mkdirs() || root.isDirectory());
        syncing = true;
        try {
            for (int i = 0; i < flags.length; i++) {
                switches[i].setChecked(available && ConfigFiles.hasFlag(root, flags[i]));
                switches[i].setEnabled(available);
            }
        } finally { syncing = false; }
        if (!allowed) {
            status.setText("Storage access required");
            status.setTextColor(WARN);
        } else if (!available) {
            status.setText("Media directory unavailable");
            status.setTextColor(WARN);
        } else {
            boolean disabled = ConfigFiles.hasFlag(root, flags[0]);
            status.setText(disabled ? "Module disabled in settings" : "Module allowed in settings");
            status.setTextColor(disabled ? MUTED : ACCENT);
        }
        accessButton.setText(allowed ? "Refresh storage" : "Grant storage access");
        mediaLine(videoStatus, root, "virtual.mp4", available);
        mediaLine(imageStatus, root, "1000.bmp", available);
    }

    private void mediaLine(TextView view, File root, String name, boolean available) {
        File file = new File(root, name);
        boolean ready = available && file.isFile() && file.length() > 0;
        view.setText(name + "  ·  " + (ready ? "Found" : available ? "Missing or empty" : "Not checked"));
        view.setTextColor(ready ? ACCENT : MUTED);
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color); bg.setCornerRadius(dp(radius)); if (stroke != 0) bg.setStroke(dp(1), stroke);
        return bg;
    }
    private LinearLayout card() {
        LinearLayout l = column(); l.setBackground(shape(CARD, BORDER, 18));
        l.setPadding(dp(16), dp(16), dp(16), dp(16)); return l;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setLineSpacing(dp(2), 1f);
        return t;
    }
    private void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2); params.topMargin = dp(top); parent.addView(child, params);
    }
    private TextView action(String value, boolean primary, View.OnClickListener listener) {
        TextView b = text(value, 14, primary ? BG : ACCENT, true);
        b.setGravity(Gravity.CENTER); b.setMinHeight(dp(48)); b.setPadding(dp(12), dp(12), dp(12), dp(12));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x337A9BA8), shape(primary ? ACCENT : CARD, primary ? 0 : BORDER, 12), null));
        b.setClickable(true); b.setFocusable(true); b.setOnClickListener(listener); return b;
    }
}
