package com.wwm.redeem;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.graphics.Color;

import androidx.work.WorkManager;
import androidx.work.PeriodicWorkRequest;
import androidx.work.ExistingPeriodicWorkPolicy;

import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    private TextView result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 30);
        layout.setBackgroundColor(Color.rgb(20, 24, 32));

        TextView title = new TextView(this);
        title.setText("WWM REDEEM MONITOR");
        title.setTextSize(23);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        Button refresh = new Button(this);
        refresh.setText("REFRESH KODE");
        layout.addView(refresh);

        result = new TextView(this);
        result.setTextColor(Color.WHITE);
        result.setTextSize(17);
        result.setPadding(0, 30, 0, 0);
        result.setText("Pemantauan otomatis aktif setiap 15 menit.");
        layout.addView(result);

        setContentView(layout);

        refresh.setOnClickListener(v ->
            result.setText("Pengecekan otomatis aktif. Tekan lagi setelah beberapa saat.")
        );

        startMonitoring();
        requestNotificationPermission();
    }

    private void startMonitoring() {
        PeriodicWorkRequest work =
            new PeriodicWorkRequest.Builder(
                CodeWorker.class,
                15,
                TimeUnit.MINUTES
            ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "WWM_CODE_MONITOR",
            ExistingPeriodicWorkPolicy.KEEP,
            work
        );
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    100
                );
            }
        }
    }
}
