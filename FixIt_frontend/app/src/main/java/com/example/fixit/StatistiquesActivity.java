package com.example.fixit;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatistiquesActivity extends Activity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private LinearLayout statsContainer;
    private TextView loadingText;
    private Button refreshButton;
    private Button backButton;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final int olive = Color.rgb(75, 85, 48);
    private final int secondary = Color.rgb(120, 120, 110);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistiques);

        statsContainer = findViewById(R.id.statsContainer);
        loadingText = findViewById(R.id.loadingText);
        refreshButton = findViewById(R.id.refreshButton);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());
        refreshButton.setOnClickListener(v -> chargerStatistiques());

        chargerStatistiques();
    }

    private void chargerStatistiques() {

        loadingText.setVisibility(View.VISIBLE);
        loadingText.setText("Chargement des statistiques...");
        loadingText.setTextColor(secondary);

        statsContainer.removeAllViews();
        refreshButton.setEnabled(false);

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/statistiques/dashboard"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception("Réponse vide du serveur");
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                if (responseCode >= 200 && responseCode < 300) {

                    JSONObject json = new JSONObject(response.toString());

                    runOnUiThread(() -> afficherStatistiques(json));

                } else {

                    runOnUiThread(() ->
                            afficherErreur("Erreur serveur : " + responseCode)
                    );
                }

            } catch (Exception e) {

                runOnUiThread(() ->
                        afficherErreur(
                                "Impossible de charger les statistiques. Vérifiez le backend."
                        )
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private void afficherStatistiques(JSONObject json) {

        statsContainer.removeAllViews();
        loadingText.setVisibility(View.GONE);
        refreshButton.setEnabled(true);

        ajouterTitre("VUE GÉNÉRALE");

        ajouterCarteLarge(
                "Total des signalements",
                json.optInt("totalSignalements", 0)
        );

        ajouterTitre("SIGNALEMENTS");

        LinearLayout ligne1 = creerLigne();

        ligne1.addView(creerCarte(
                "En attente",
                json.optInt("signalementsEnAttente", 0)
        ));

        ligne1.addView(creerCarte(
                "Acceptés",
                json.optInt("signalementsAcceptes", 0)
        ));

        statsContainer.addView(ligne1);

        LinearLayout ligne2 = creerLigne();

        ligne2.addView(creerCarte(
                "En cours",
                json.optInt("signalementsEnCours", 0)
        ));

        ligne2.addView(creerCarte(
                "Résolus",
                json.optInt("signalementsResolus", 0)
        ));

        statsContainer.addView(ligne2);

        ajouterCarteLarge(
                "Rejetés",
                json.optInt("signalementsRejetes", 0)
        );

        ajouterTitre("INTERVENTIONS");

        ajouterCarteLarge(
                "Total des interventions",
                json.optInt("totalInterventions", 0)
        );

        LinearLayout ligne3 = creerLigne();

        ligne3.addView(creerCarte(
                "En attente",
                json.optInt("interventionsEnAttente", 0)
        ));

        ligne3.addView(creerCarte(
                "En cours",
                json.optInt("interventionsEnCours", 0)
        ));

        statsContainer.addView(ligne3);

        ajouterCarteLarge(
                "Terminées",
                json.optInt("interventionsTerminees", 0)
        );

        // Décisions des citoyens sur les résolutions
        ajouterTitre("RETOUR DES CITOYENS");

        LinearLayout ligne4 = creerLigne();

        ligne4.addView(creerCarte(
                "Résolutions confirmées",
                json.optInt("resolutionsConfirmees", 0)
        ));

        ligne4.addView(creerCarte(
                "Résolutions contestées",
                json.optInt("resolutionsContestees", 0)
        ));

        statsContainer.addView(ligne4);
    }

    private void ajouterTitre(String titre) {

        TextView text = new TextView(this);

        text.setText(titre);
        text.setTextSize(14);
        text.setTextColor(olive);
        text.setTypeface(null, Typeface.BOLD);
        text.setLetterSpacing(0.08f);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(20), 0, dp(10));
        text.setLayoutParams(params);

        statsContainer.addView(text);
    }

    private LinearLayout creerLigne() {

        LinearLayout ligne = new LinearLayout(this);
        ligne.setOrientation(LinearLayout.HORIZONTAL);
        ligne.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(10));
        ligne.setLayoutParams(params);

        return ligne;
    }

    private LinearLayout creerCarte(String titre, int valeur) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));
        background.setStroke(dp(1), Color.rgb(225, 222, 211));

        card.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0,
                        dp(100),
                        1
                );

        params.setMargins(0, 0, dp(10), 0);
        card.setLayoutParams(params);

        TextView valueText = new TextView(this);
        valueText.setText(String.valueOf(valeur));
        valueText.setTextSize(27);
        valueText.setTextColor(olive);
        valueText.setTypeface(null, Typeface.BOLD);

        TextView titleText = new TextView(this);
        titleText.setText(titre);
        titleText.setTextSize(13);
        titleText.setTextColor(secondary);

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        titleParams.setMargins(0, dp(5), 0, 0);
        titleText.setLayoutParams(titleParams);

        card.addView(valueText);
        card.addView(titleText);

        return card;
    }

    private void ajouterCarteLarge(String titre, int valeur) {

        LinearLayout card = creerCarte(titre, valeur);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(100)
                );

        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);

        statsContainer.addView(card);
    }

    private void afficherErreur(String message) {

        loadingText.setVisibility(View.VISIBLE);
        loadingText.setText(message);
        loadingText.setTextColor(Color.rgb(170, 65, 55));

        refreshButton.setEnabled(true);
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}