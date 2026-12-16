package com.example.fixit;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AgentActivity extends Activity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private long agentId;
    private String nom;

    private TextView txtWelcome;
    private TextView txtPending;
    private TextView txtInProgress;
    private TextView txtCompleted;
    private TextView txtStatsMessage;

    private TextView btnInterventions;
    private TextView btnLogout;
    private TextView txtNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_agent);

        agentId = getIntent().getLongExtra("id", -1);
        nom = getIntent().getStringExtra("nom");

        txtWelcome = findViewById(R.id.txtWelcome);

        txtPending = findViewById(R.id.txtPending);
        txtInProgress = findViewById(R.id.txtInProgress);
        txtCompleted = findViewById(R.id.txtCompleted);
        txtStatsMessage = findViewById(R.id.txtStatsMessage);

        btnInterventions = findViewById(R.id.btnInterventions);
        btnLogout = findViewById(R.id.btnLogout);
        txtNotifications = findViewById(R.id.txtNotifications);

        if (nom != null && !nom.trim().isEmpty()) {
            txtWelcome.setText("Bonjour, " + nom + " !");
        } else {
            txtWelcome.setText("Bienvenue dans votre espace !");
        }

        btnInterventions.setOnClickListener(v ->
                openInterventions()
        );

        txtNotifications.setOnClickListener(v ->
                openNotifications()
        );

        btnLogout.setOnClickListener(v ->
                logout()
        );
    }

    private void openInterventions() {

        Intent intent = new Intent(
                AgentActivity.this,
                MyInterventionsActivity.class
        );

        intent.putExtra("id", agentId);
        intent.putExtra("nom", nom);

        startActivity(intent);
    }

    private void openNotifications() {

        Intent intent = new Intent(
                AgentActivity.this,
                NotificationsActivity.class
        );

        intent.putExtra("id", agentId);

        startActivity(intent);
    }

    private void logout() {

        Intent intent = new Intent(
                AgentActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void loadStats() {

        executor.execute(() -> {

            try {

                JSONArray interventions = getArray(
                        BASE_URL + "/api/interventions/agent/" + agentId
                );

                int pending = 0;
                int inProgress = 0;
                int completed = 0;

                for (int i = 0; i < interventions.length(); i++) {

                    JSONObject intervention =
                            interventions.getJSONObject(i);

                    String status = intervention.optString("statut");

                    if ("EN_ATTENTE".equals(status)) {
                        pending++;
                    } else if ("EN_COURS".equals(status)) {
                        inProgress++;
                    } else if ("TERMINEE".equals(status)) {
                        completed++;
                    }
                }

                int finalPending = pending;
                int finalProgress = inProgress;
                int finalCompleted = completed;

                runOnUiThread(() -> {

                    txtPending.setText(String.valueOf(finalPending));
                    txtInProgress.setText(String.valueOf(finalProgress));
                    txtCompleted.setText(String.valueOf(finalCompleted));

                    txtStatsMessage.setText(
                            "Vos statistiques sont à jour."
                    );
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    txtPending.setText("—");
                    txtInProgress.setText("—");
                    txtCompleted.setText("—");

                    txtStatsMessage.setText(
                            "Impossible de charger les statistiques. Vérifiez votre connexion."
                    );
                });
            }
        });
    }

    static JSONArray getArray(String urlString) throws Exception {

        HttpURLConnection connection =
                (HttpURLConnection) new URL(urlString).openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int code = connection.getResponseCode();

        if (code < 200 || code >= 300) {
            connection.disconnect();
            throw new Exception("Erreur serveur : " + code);
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
        );

        StringBuilder result = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();
        connection.disconnect();

        return new JSONArray(result.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (txtPending != null) {
            loadStats();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}