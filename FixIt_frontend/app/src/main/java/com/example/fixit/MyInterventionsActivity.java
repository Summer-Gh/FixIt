package com.example.fixit;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyInterventionsActivity extends Activity {

    private final String BASE_URL = "http://10.0.2.2:8081";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private long agentId;
    private String nom;
    private LinearLayout listContainer;
    private TextView loading;

    private final int GREEN = Color.rgb(27, 91, 65);
    private final int LIGHT = Color.rgb(246, 249, 246);
    private final int DARK = Color.rgb(35, 45, 39);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        agentId = getIntent().getLongExtra("id", -1);
        nom = getIntent().getStringExtra("nom");

        buildScreen();
        loadInterventions();
    }

    private void buildScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(LIGHT);
        root.setPadding(20, 25, 20, 15);

        TextView header = new TextView(this);
        header.setText("FixIt  |  Mes interventions");
        header.setTextSize(22);
        header.setTextColor(GREEN);
        header.setTypeface(null, Typeface.BOLD);
        root.addView(header);

        Button back = new Button(this);
        back.setText("← Retour au tableau de bord");
        back.setAllCaps(false);
        back.setTextColor(GREEN);
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        loading = new TextView(this);
        loading.setText("Chargement de vos interventions...");
        loading.setTextSize(15);
        loading.setTextColor(DARK);
        loading.setPadding(0, 20, 0, 15);
        root.addView(loading);

        ScrollView scroll = new ScrollView(this);
        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);

        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    private void loadInterventions() {

        loading.setText("Chargement de vos interventions...");
        listContainer.removeAllViews();

        executor.execute(() -> {
            try {
                JSONArray interventions = AgentActivity.getArray(
                        BASE_URL + "/api/interventions/agent/" + agentId);

                JSONArray reports = new JSONArray();

                for (int i = 0; i < interventions.length(); i++) {
                    JSONObject intervention = interventions.getJSONObject(i);

                    long reportId = intervention.optLong("idSignalement");
                    JSONObject report = getObject(
                            BASE_URL + "/api/signalements/" + reportId);

                    JSONObject combined = new JSONObject();
                    combined.put("intervention", intervention);
                    combined.put("report", report);
                    reports.put(combined);
                }

                runOnUiThread(() -> {
                    loading.setText(reports.length() == 0
                            ? "Aucune intervention ne vous est attribuée pour le moment."
                            : reports.length() + " intervention(s) trouvée(s)");

                    for (int i = 0; i < reports.length(); i++) {
                        try {
                            addInterventionCard(reports.getJSONObject(i));
                        } catch (Exception ignored) {
                        }
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        loading.setText("Erreur lors du chargement. Vérifiez la connexion au serveur."));
            }
        });
    }

    private JSONObject getObject(String urlString) throws Exception {
        HttpURLConnection connection =
                (HttpURLConnection) new URL(urlString).openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) {
            connection.disconnect();
            throw new Exception("Erreur HTTP " + code);
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()));

        StringBuilder result = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();
        connection.disconnect();

        return new JSONObject(result.toString());
    }

    private void addInterventionCard(JSONObject combined) throws Exception {

        JSONObject intervention = combined.getJSONObject("intervention");
        JSONObject report = combined.getJSONObject("report");

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = 16;
        card.setElevation(4);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(report.optString("titre", "Signalement"));
        title.setTextSize(18);
        title.setTextColor(DARK);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView location = new TextView(this);
        location.setText("📍 " + report.optString("localisation", "Non précisée"));
        location.setTextSize(14);
        location.setTextColor(Color.DKGRAY);
        location.setPadding(0, 8, 0, 8);
        card.addView(location);

        TextView date = new TextView(this);
        date.setText("Date prévue : " +
                intervention.optString("datePrevisionnelle", "Non définie"));
        date.setTextSize(14);
        date.setTextColor(Color.DKGRAY);
        card.addView(date);

        TextView status = new TextView(this);
        status.setText("Statut : " + intervention.optString("statut"));
        status.setTextSize(14);
        status.setTextColor(GREEN);
        status.setTypeface(null, Typeface.BOLD);
        status.setPadding(0, 8, 0, 12);
        card.addView(status);

        Button details = new Button(this);
        details.setText("Voir les détails");
        details.setAllCaps(false);
        details.setTextColor(Color.WHITE);
        details.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(GREEN));

        details.setOnClickListener(v -> {
            Intent intent = new Intent(this, InterventionDetailsActivity.class);
            intent.putExtra("intervention", intervention.toString());
            intent.putExtra("report", report.toString());
            intent.putExtra("agentId", agentId);
            startActivity(intent);
        });

        card.addView(details);
        listContainer.addView(card);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (listContainer != null) loadInterventions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}