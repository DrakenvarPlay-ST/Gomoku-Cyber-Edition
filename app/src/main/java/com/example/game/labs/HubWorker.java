package com.example.game.labs;

import android.content.Context;
import android.util.Log;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class HubWorker extends Worker {

    private static final String TAG = "TOMOKU_SYNC";

    private static final String WORK_NAME = "tomoku-refresh";

    public HubWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    // Настройка фонового обновления
    public static void schedule(Context context, boolean enabled) {

        WorkManager manager =
                WorkManager.getInstance(context);

        if (!enabled) {
            manager.cancelUniqueWork(WORK_NAME);
            return;
        }

        Constraints constraints =
                new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build();

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        HubWorker.class,
                        60,
                        TimeUnit.MINUTES
                )
                        .setConstraints(constraints)
                        .setBackoffCriteria(
                                BackoffPolicy.EXPONENTIAL,
                                1,
                                TimeUnit.MINUTES
                        )
                        .build();

        manager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }

    // Выполнение фоновой задачи
    @Override
    public Result doWork() {

        try {

            int count = refresh(getApplicationContext());

            Log.i(TAG, "rows=" + count);

            return Result.success();

        } catch (IOException e) {

            Log.w(TAG, "retry", e);

            return Result.retry();

        } catch (Exception e) {

            Log.e(TAG, "invalid response", e);

            return Result.failure();
        }
    }

    // Получение данных через GitHub API
    public static synchronized int refresh(Context context)
            throws IOException, JSONException {

        URL url = new URL(
                "https://api.github.com/search/repositories"
                        + "?q=gomoku+android+in:name,description,readme"
                        + "&sort=stars"
                        + "&order=desc"
                        + "&per_page=20"
        );

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setConnectTimeout(9000);
        connection.setReadTimeout(12000);
        connection.setRequestMethod("GET");

        connection.setRequestProperty(
                "User-Agent",
                "Tomoku-Android-Lab"
        );

        connection.setRequestProperty(
                "Accept",
                "application/vnd.github+json"
        );

        try {

            int code = connection.getResponseCode();

            if (code == 403 || code == 429 || code >= 500) {
                throw new IOException("HTTP " + code);
            }

            if (code != 200) {
                throw new JSONException("HTTP " + code);
            }

            StringBuilder body = new StringBuilder();

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(
                                         connection.getInputStream(),
                                         "UTF-8"
                                 )
                         )) {

                String line;

                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }
            }

            JSONObject response =
                    new JSONObject(body.toString());

            if (response.optBoolean("incomplete_results")) {
                throw new IOException("Partial response");
            }

            JSONArray array =
                    response.getJSONArray("items");

            long timestamp = System.currentTimeMillis();

            List<HubDb.Project> items = new ArrayList<>();

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                HubDb.Project item = new HubDb.Project();

                item.id = object.getLong("id");

                item.title = object.getString("full_name");

                item.info = object.isNull("description")
                        ? "Без описания"
                        : object.getString("description");

                item.stars =
                        object.getInt("stargazers_count");

                item.fetched = timestamp;

                items.add(item);
            }

            // Сохранение полученных данных в Room
            HubDb.from(context).replace(items, timestamp);

            return items.size();

        } finally {

            connection.disconnect();
        }
    }
}