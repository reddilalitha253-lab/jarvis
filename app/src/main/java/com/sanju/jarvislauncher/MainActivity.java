package com.sanju.jarvislauncher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout appList;
    private EditText searchBox;
    private final List<AppEntry> apps = new ArrayList<>();

    private static class AppEntry {
        String name;
        String packageName;

        AppEntry(String name, String packageName) {
            this.name = name;
            this.packageName = packageName;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 36, 24, 20);
        root.setBackgroundColor(Color.rgb(5, 13, 27));

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(0, 220, 255));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("PERSONAL AI HOME SYSTEM");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        TextView status = new TextView(this);
        status.setText("SYSTEM ONLINE  •  LAUNCHER READY");
        status.setTextColor(Color.rgb(0, 220, 150));
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 24, 0, 20);
        root.addView(status);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setHint("Search your applications...");
        searchBox.setHintTextColor(Color.GRAY);
        searchBox.setTextColor(Color.WHITE);
        searchBox.setPadding(18, 12, 18, 12);
        searchBox.setBackgroundColor(Color.rgb(24, 39, 58));
        root.addView(searchBox);

        TextView heading = new TextView(this);
        heading.setText("YOUR APPLICATIONS");
        heading.setTextColor(Color.rgb(0, 220, 255));
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(0, 24, 0, 12);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appList);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        loadApps();

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                showApps(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(0);

        for (ApplicationInfo info : installed) {
            Intent launchIntent = pm.getLaunchIntentForPackage(info.packageName);

            if (launchIntent != null && !info.packageName.equals(getPackageName())) {
                String label = pm.getApplicationLabel(info).toString();
                apps.add(new AppEntry(label, info.packageName));
            }
        }

        Collections.sort(apps, (a, b) ->
                a.name.compareToIgnoreCase(b.name));

        showApps("");
    }

    private void showApps(String query) {
        appList.removeAllViews();

        String filter = query.toLowerCase(Locale.ROOT);
        int count = 0;

        for (AppEntry app : apps) {
            if (!app.name.toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }

            TextView item = new TextView(this);
            item.setText("  ◈   " + app.name);
            item.setTextSize(17);
            item.setTextColor(Color.WHITE);
            item.setPadding(18, 18, 18, 18);
            item.setBackgroundColor(Color.rgb(18, 32, 49));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 5, 0, 5);
            appList.addView(item, params);

            item.setOnClickListener(v -> {
                Intent intent = getPackageManager()
                        .getLaunchIntentForPackage(app.packageName);
                if (intent != null) {
                    startActivity(intent);
                }
            });

            count++;
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No applications found.");
            empty.setTextColor(Color.LTGRAY);
            empty.setPadding(12, 20, 12, 20);
            appList.addView(empty);
        }
    }
}
