package com.wwm.redeem;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class CodeWorker extends Worker {

    private static final String DATA_URL =
        "https://raw.githubusercontent.com/xcodesokuryu-web/wwm-reedem-detector/refs/heads/main/codes.json";

    public CodeWorker(@NonNull Context context,
                      @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            URL url = new URL(DATA_URL);
            HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            );

            StringBuilder data = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                data.append(line);
            }

            reader.close();
            connection.disconnect();

            JSONObject json = new JSONObject(data.toString());
            JSONArray codes = json.getJSONArray("codes");

            String oldCodes = getApplicationContext()
                .getSharedPreferences("wwm", Context.MODE_PRIVATE)
                .getString("codes", "");

            String currentCodes = codes.toString();

            if (!currentCodes.equals(oldCodes) && codes.length() > 0) {
                showNotification(codes.length());

                getApplicationContext()
                    .getSharedPreferences("wwm", Context.MODE_PRIVATE)
                    .edit()
                    .putString("codes", currentCodes)
                    .apply();
            }

            return Result.success();

        } catch (Exception e) {
            return Result.retry();
        }
    }

    private void showNotification(int count) {
        Context context = getApplicationContext();
        String channelId = "wwm_codes";

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                channelId,
                "WWM Redeem Codes",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder notification =
            new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("WWM Redeem Code Baru!")
                .setContentText(count + " kode tersedia. Buka aplikasi untuk melihat.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context)
            .notify(1001, notification.build());
    }
}
