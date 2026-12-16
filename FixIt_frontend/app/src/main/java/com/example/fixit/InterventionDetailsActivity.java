package com.example.fixit;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InterventionDetailsActivity extends Activity {

    private final String BASE_URL = "http://10.0.2.2:8081";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private JSONObject intervention;
    private JSONObject report;

    private long agentId;
    private long interventionId;

    private LinearLayout root;
    private Button btnAction;
    private TextView txtStatus;

    private final int GREEN = Color.rgb(27, 91, 65);
    private final int LIGHT = Color.rgb(246, 249, 246);
    private final int DARK = Color.rgb(35, 45, 39);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        agentId = getIntent().getLongExtra("agentId", -1);

        try {
            intervention = new JSONObject(
                    getIntent().getStringExtra("intervention"));

            report = new JSONObject(
                    getIntent().getStringExtra("report"));

            interventionId = intervention.optLong("idIntervention");

        } catch (Exception e) {
            Toast.makeText(this, "Impossible de charger les détails.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        buildScreen();
        loadPhoto();
    }

    private void buildScreen() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(LIGHT);
        root.setPadding(20, 25, 20, 20);

        TextView header = new TextView(this);
        header.setText("FixIt  |  Détails de l'intervention");
        header.setTextSize(21);
        header.setTextColor(GREEN);
        header.setTypeface(null, Typeface.BOLD);
        root.addView(header);

        Button back = new Button(this);
        back.setText("← Retour aux interventions");
        back.setAllCaps(false);
        back.setTextColor(GREEN);
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 12, 0, 20);
        scroll.addView(content);

        TextView title = makeText(
                report.optString("titre", "Signalement"), 23, true);
        content.addView(title);

        txtStatus = makeText(
                "Statut de l'intervention : " +
                        intervention.optString("statut"), 16, true);
        txtStatus.setTextColor(GREEN);
        txtStatus.setPadding(0, 12, 0, 18);
        content.addView(txtStatus);

        addSection(content, "Description");
        content.addView(makeText(
                report.optString("description", "Aucune description."), 15, false));

        addSection(content, "Localisation");
        content.addView(makeText(
                "📍 " + report.optString("localisation", "Non précisée"), 15, false));

        addSection(content, "Catégorie");
        content.addView(makeText(
                report.optString("libelleCategorie", "Non précisée"), 15, false));

        addSection(content, "Date prévue de l'intervention");
        content.addView(makeText(
                intervention.optString("datePrevisionnelle", "Non définie"), 15, false));

        addSection(content, "Photo du signalement");
        ImageView photo = new ImageView(this);
        photo.setAdjustViewBounds(true);
        photo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        photo.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams photoParams =
                new LinearLayout.LayoutParams(-1, 220);
        photoParams.topMargin = 8;
        content.addView(photo, photoParams);

        String photoPath = report.optString("photo", "");
        if (!photoPath.isEmpty() && !photoPath.equals("null")) {
            loadPhotoInto(photo, photoPath);
        } else {
            TextView noPhoto = makeText("Aucune photo disponible.", 14, false);
            content.addView(noPhoto);
        }

        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        btnAction = new Button(this);
        btnAction.setAllCaps(false);
        btnAction.setTextColor(Color.WHITE);
        btnAction.setTextSize(16);
        btnAction.setTypeface(null, Typeface.BOLD);
        btnAction.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(GREEN));

        String status = intervention.optString("statut");

        if ("EN_ATTENTE".equals(status)) {
            btnAction.setText("Commencer l'intervention");
            btnAction.setOnClickListener(v ->
                    updateStatus("EN_COURS", "Intervention commencée."));
            root.addView(btnAction);
        } else if ("EN_COURS".equals(status)) {
            btnAction.setText("Marquer comme terminée");
            btnAction.setOnClickListener(v ->
                    updateStatus("TERMINEE", "Intervention terminée."));
            root.addView(btnAction);
        } else {
            btnAction.setText("Intervention terminée ✓");
            btnAction.setEnabled(false);
            root.addView(btnAction);
        }

        setContentView(root);
    }

    private TextView makeText(String value, int size, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(DARK);
        if (bold) text.setTypeface(null, Typeface.BOLD);
        return text;
    }

    private void addSection(LinearLayout content, String label) {
        TextView heading = makeText(label, 17, true);
        heading.setTextColor(GREEN);
        heading.setPadding(0, 20, 0, 7);
        content.addView(heading);
    }

    private void loadPhotoInto(ImageView imageView, String path) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + path);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                InputStream input = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                input.close();

                runOnUiThread(() -> {
                    if (bitmap != null) imageView.setImageBitmap(bitmap);
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Impossible de charger la photo.",
                                Toast.LENGTH_SHORT).show());
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void loadPhoto() {
        // The photo is loaded directly into the ImageView in buildScreen().
    }

    private void updateStatus(String newStatus, String commentaire) {

        btnAction.setEnabled(false);
        btnAction.setText("Mise à jour...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/interventions/" +
                                interventionId + "/statut");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("PUT");
                connection.setRequestProperty(
                        "Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                JSONObject body = new JSONObject();
                body.put("statut", newStatus);
                body.put("commentaire", commentaire);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = connection.getResponseCode();

                InputStream input = (code >= 200 && code < 300)
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (input != null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(input));

                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                    input.close();
                }

                if (code >= 200 && code < 300) {
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                newStatus.equals("EN_COURS")
                                        ? "Intervention commencée !"
                                        : "Intervention terminée !",
                                Toast.LENGTH_LONG).show();
                        finish();
                    });
                } else {
                    String error = response.toString();
                    runOnUiThread(() -> {
                        btnAction.setEnabled(true);
                        btnAction.setText("Réessayer");
                        Toast.makeText(this,
                                "Erreur : " + error,
                                Toast.LENGTH_LONG).show();
                    });
                }

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnAction.setEnabled(true);
                    btnAction.setText("Réessayer");
                    Toast.makeText(this,
                            "Erreur de connexion au serveur.",
                            Toast.LENGTH_LONG).show();
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
