package com.example.fixit;

import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private LinearLayout containerNotifications;
    private ExecutorService executorService;

    private long idUtilisateur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        containerNotifications = findViewById(R.id.containerNotifications);

        TextView btnBackDashboard = findViewById(R.id.btnBackDashboard);
        btnBackDashboard.setOnClickListener(v -> finish());

        idUtilisateur = getIntent().getLongExtra("id", -1);

        if (idUtilisateur == -1) {
            idUtilisateur = getIntent().getIntExtra("id", -1);
        }

        executorService = Executors.newSingleThreadExecutor();

        if (idUtilisateur != -1) {
            chargerNotifications();
        } else {
            afficherMessage("Impossible de récupérer votre identifiant.");
        }
    }

    // Load notifications from the backend
    private void chargerNotifications() {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/notifications/utilisateur/" + idUtilisateur
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    String response = lireReponse(connection.getInputStream());

                    JSONArray notifications = new JSONArray(response);

                    runOnUiThread(() -> afficherNotifications(notifications));

                } else {

                    String error = lireErreur(connection);

                    afficherMessage("Erreur de chargement : " + error);
                }

            } catch (Exception e) {

                afficherMessage("Erreur de connexion au serveur.");

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Display notifications
    private void afficherNotifications(JSONArray notifications) {

        containerNotifications.removeAllViews();

        if (notifications.length() == 0) {

            TextView emptyMessage = new TextView(this);

            emptyMessage.setText("Vous n'avez aucune notification pour le moment.");
            emptyMessage.setTextColor(getResources().getColor(R.color.text_secondary));
            emptyMessage.setTextSize(15);
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(16, 40, 16, 40);

            containerNotifications.addView(emptyMessage);

            return;
        }

        for (int i = 0; i < notifications.length(); i++) {

            try {

                JSONObject notification = notifications.getJSONObject(i);

                long idNotification = notification.getLong("idNotification");

                String message = notification.optString(
                        "message", "Nouvelle notification"
                );

                String date = notification.optString(
                        "dateCreation", ""
                );

                boolean estLue = notification.optBoolean("estLue", false);

                // Notification card
                LinearLayout card = new LinearLayout(this);

                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(20, 18, 20, 18);
                card.setBackgroundResource(R.drawable.cardstyle);

                LinearLayout.LayoutParams cardParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                cardParams.setMargins(0, 0, 0, 16);

                card.setLayoutParams(cardParams);

                // Read / unread status
                TextView txtStatut = new TextView(this);

                if (estLue) {
                    txtStatut.setText("✓  Lue");
                    txtStatut.setTextColor(
                            getResources().getColor(R.color.text_secondary)
                    );
                } else {
                    txtStatut.setText("●  Non lue");
                    txtStatut.setTextColor(
                            getResources().getColor(R.color.deep_olive)
                    );
                }

                txtStatut.setTextSize(13);
                txtStatut.setTypeface(null, Typeface.BOLD);

                card.addView(txtStatut);

                // Notification message
                TextView txtMessage = new TextView(this);

                txtMessage.setText(message);
                txtMessage.setTextColor(
                        getResources().getColor(R.color.text_primary)
                );
                txtMessage.setTextSize(15);
                txtMessage.setPadding(0, 12, 0, 0);

                card.addView(txtMessage);

                // Notification date
                TextView txtDate = new TextView(this);

                txtDate.setText(date.replace("T", "  "));
                txtDate.setTextColor(
                        getResources().getColor(R.color.text_secondary)
                );
                txtDate.setTextSize(12);
                txtDate.setPadding(0, 10, 0, 0);

                card.addView(txtDate);

                // Actions
                LinearLayout actions = new LinearLayout(this);
                actions.setOrientation(LinearLayout.HORIZONTAL);
                actions.setGravity(Gravity.END);
                actions.setPadding(0, 14, 0, 0);

                if (!estLue) {

                    TextView btnMarkRead = new TextView(this);

                    btnMarkRead.setText("Marquer comme lue");
                    btnMarkRead.setTextColor(
                            getResources().getColor(R.color.deep_olive)
                    );
                    btnMarkRead.setTextSize(13);
                    btnMarkRead.setTypeface(null, Typeface.BOLD);
                    btnMarkRead.setPadding(8, 8, 16, 8);

                    btnMarkRead.setOnClickListener(v ->
                            marquerCommeLue(idNotification)
                    );

                    actions.addView(btnMarkRead);
                }

                TextView btnDelete = new TextView(this);

                btnDelete.setText("Supprimer");
                btnDelete.setTextColor(
                        getResources().getColor(R.color.earth_brown)
                );
                btnDelete.setTextSize(13);
                btnDelete.setTypeface(null, Typeface.BOLD);
                btnDelete.setPadding(16, 8, 8, 8);

                btnDelete.setOnClickListener(v ->
                        supprimerNotification(idNotification)
                );

                actions.addView(btnDelete);

                card.addView(actions);

                containerNotifications.addView(card);

            } catch (Exception e) {

                afficherMessage("Erreur lors de l'affichage d'une notification.");
            }
        }
    }

    // Mark a notification as read
    private void marquerCommeLue(long idNotification) {

        executerAction(
                "/api/notifications/utilisateur/"
                        + idUtilisateur + "/" + idNotification + "/lue",
                "PUT",
                "Notification marquée comme lue."
        );
    }

    // Delete a notification
    private void supprimerNotification(long idNotification) {

        executerAction(
                "/api/notifications/utilisateur/"
                        + idUtilisateur + "/" + idNotification,
                "DELETE",
                "Notification supprimée."
        );
    }

    // Execute PUT or DELETE request
    private void executerAction(
            String endpoint,
            String method,
            String successMessage) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(BASE_URL + endpoint);

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode >= 200 && responseCode < 300) {

                    runOnUiThread(() -> {
                        Toast.makeText(
                                NotificationsActivity.this,
                                successMessage,
                                Toast.LENGTH_SHORT
                        ).show();

                        chargerNotifications();
                    });

                } else {

                    String error = lireErreur(connection);

                    afficherMessage("Erreur : " + error);
                }

            } catch (Exception e) {

                afficherMessage("Erreur de connexion au serveur.");

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Read server response
    private String lireReponse(InputStream inputStream) throws Exception {

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream)
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();

        return response.toString();
    }

    // Read error response
    private String lireErreur(HttpURLConnection connection) {

        try {
            InputStream errorStream = connection.getErrorStream();

            if (errorStream != null) {
                return lireReponse(errorStream);
            }

        } catch (Exception ignored) {
        }

        return "Une erreur est survenue.";
    }

    private void afficherMessage(String message) {

        runOnUiThread(() ->
                Toast.makeText(
                        NotificationsActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executorService != null) {
            executorService.shutdownNow();
        }
    }
}