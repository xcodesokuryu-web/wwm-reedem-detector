package com.wwm.redeem;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.graphics.Color;
import android.os.StrictMode;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {

    private TextView result;
    private final String DATA_URL =
        "https://raw.githubusercontent.com/xcodesokuryu-web/wwm-reedem-detector/refs/heads/main/codes.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        StrictMode.setThreadPolicy(
            new StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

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
        layout.addView(result);

        setContentView(layout);

        refresh.setOnClickListener(v -> loadCodes());

        loadCodes();
    }

    private void loadCodes() {
        result.setText("Memuat kode redeem...");

        new Thread(() -> {
            String output = "Belum ada kode redeem.";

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

                if (codes.length() > 0) {
                    output = "KODE REDEEM TERDETEKSI:\n\n";

                    for (int i = 0; i < codes.length(); i++) {
                        output += "🎁 " + codes.getString(i) + "\n\n";
                    }
                }

            } catch (Exception e) {
                output = "Gagal mengambil data.\nPeriksa koneksi internet.";
            }

            final String finalOutput = output;

            runOnUiThread(() -> result.setText(finalOutput));

        }).start();
    }
}
