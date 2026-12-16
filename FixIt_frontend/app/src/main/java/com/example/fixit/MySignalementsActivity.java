package com.example.fixit;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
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

public class MySignalementsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private LinearLayout containerSignalements;
    private ExecutorService executorService;
    private long idCitoyen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_signalements);

        containerSignalements = findViewById(R.id.containerSignalements);

        findViewById(R.id.btnBackDashboard).setOnClickListener(v -> finish());

        idCitoyen = getIntent().getLongExtra("id", -1);

        if (idCitoyen == -1) {
            idCitoyen = getIntent().getIntExtra("id", -1);
        }

        executorService = Executors.newSingleThreadExecutor();

        if (idCitoyen != -1) {
            chargerSignalements();
        } else {
            afficherMessage("Impossible de récupérer votre identifiant.");
        }
    }

    private void chargerSignalements() {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/signalements/citoyen/" + idCitoyen
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int code = connection.getResponseCode();

                if (code == HttpURLConnection.HTTP_OK) {

                    String response = lireReponse(connection.getInputStream());
                    JSONArray signalements = new JSONArray(response);

                    runOnUiThread(() -> afficherSignalements(signalements));

                } else {
                    afficherMessage("Erreur de chargement : " + code);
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

    private String lireReponse(InputStream inputStream) throws Exception {

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8)
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        return response.toString();
    }

    private void afficherSignalements(JSONArray signalements) {

        containerSignalements.removeAllViews();

        if (signalements.length() == 0) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(
                    "Vous n'avez pas encore créé de signalement."
            );
            emptyMessage.setTextColor(
                    getResources().getColor(R.color.text_secondary)
            );
            emptyMessage.setTextSize(15);
            emptyMessage.setGravity(Gravity.CENTER);
            emptyMessage.setPadding(16, 40, 16, 40);

            containerSignalements.addView(emptyMessage);
            return;
        }

        for (int i = 0; i < signalements.length(); i++) {

            try {
                JSONObject signalement = signalements.getJSONObject(i);

                long idSignalement = signalement.optLong(
                        "idSignalement", -1
                );

                String titre = signalement.optString("titre", "Sans titre");
                String categorie = signalement.optString(
                        "categorie", "Non précisée"
                );
                String statut = signalement.optString("statut", "INCONNU");
                String description = signalement.optString("description", "");
                String localisation = signalement.optString(
                        "localisation", "Non précisée"
                );
                String photo = signalement.optString("photo", "");
                String validation = signalement.optString(
                        "validationResolution", "EN_ATTENTE"
                );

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

                // PHOTO
                if (!photo.isEmpty() && !photo.equals("null")) {

                    ImageView imageView = new ImageView(this);

                    LinearLayout.LayoutParams imageParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dpToPx(180)
                            );

                    imageParams.setMargins(0, 0, 0, 14);

                    imageView.setLayoutParams(imageParams);
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imageView.setBackgroundResource(R.drawable.cta_background);
                    imageView.setContentDescription("Photo du signalement");

                    card.addView(imageView);
                    chargerImage(photo, imageView);
                }

                // TITLE
                TextView txtTitre = new TextView(this);
                txtTitre.setText(titre);
                txtTitre.setTextColor(
                        getResources().getColor(R.color.deep_olive)
                );
                txtTitre.setTextSize(18);
                txtTitre.setTypeface(null, android.graphics.Typeface.BOLD);
                card.addView(txtTitre);

                // CATEGORY
                TextView txtCategorie = new TextView(this);
                txtCategorie.setText("Catégorie : " + categorie);
                txtCategorie.setTextColor(
                        getResources().getColor(R.color.text_secondary)
                );
                txtCategorie.setTextSize(13);
                txtCategorie.setPadding(0, 8, 0, 0);
                card.addView(txtCategorie);

                // STATUS
                TextView txtStatut = new TextView(this);
                txtStatut.setText("Statut : " + statut.replace("_", " "));
                txtStatut.setTextColor(
                        getResources().getColor(R.color.deep_olive)
                );
                txtStatut.setTextSize(14);
                txtStatut.setTypeface(null, android.graphics.Typeface.BOLD);
                txtStatut.setPadding(0, 12, 0, 0);
                card.addView(txtStatut);

                // DESCRIPTION
                TextView txtDescription = new TextView(this);
                txtDescription.setText(description);
                txtDescription.setTextColor(
                        getResources().getColor(R.color.text_primary)
                );
                txtDescription.setTextSize(14);
                txtDescription.setPadding(0, 10, 0, 0);
                card.addView(txtDescription);

                // LOCATION
                TextView txtLocalisation = new TextView(this);
                txtLocalisation.setText("📍 " + localisation);
                txtLocalisation.setTextColor(
                        getResources().getColor(R.color.text_secondary)
                );
                txtLocalisation.setTextSize(13);
                txtLocalisation.setPadding(0, 12, 0, 0);
                card.addView(txtLocalisation);

                // CONFIRMATION / CONTESTATION
                if ("RESOLU".equals(statut)) {

                    ajouterValidation(
                            card,
                            idSignalement,
                            validation
                    );
                }

                containerSignalements.addView(card);

            } catch (Exception e) {
                afficherMessage("Erreur lors de l'affichage d'un signalement.");
            }
        }
    }

    // ADD RESOLUTION BUTTONS
    private void ajouterValidation(
            LinearLayout card,
            long idSignalement,
            String validation) {

        TextView title = new TextView(this);
        title.setText("Validation de la résolution");
        title.setTextColor(getResources().getColor(R.color.deep_olive));
        title.setTextSize(15);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 18, 0, 8);
        card.addView(title);

        if ("EN_ATTENTE".equals(validation)) {

            TextView question = new TextView(this);
            question.setText("Le problème a-t-il bien été résolu ?");
            question.setTextColor(
                    getResources().getColor(R.color.text_secondary)
            );
            question.setTextSize(14);
            card.addView(question);

            Button btnConfirmer = creerBouton("Confirmer la résolution");
            Button btnContester = creerBouton("Contester la résolution");

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 12, 0, 0);

            btnConfirmer.setLayoutParams(params);
            btnContester.setLayoutParams(params);

            btnConfirmer.setOnClickListener(v ->
                    envoyerValidation(
                            idSignalement,
                            "CONFIRMEE",
                            btnConfirmer,
                            btnContester
                    )
            );

            btnContester.setOnClickListener(v ->
                    envoyerValidation(
                            idSignalement,
                            "CONTESTEE",
                            btnConfirmer,
                            btnContester
                    )
            );

            card.addView(btnConfirmer);
            card.addView(btnContester);

        } else {

            TextView decision = new TextView(this);

            if ("CONFIRMEE".equals(validation)) {
                decision.setText(
                        "✓ Vous avez confirmé la résolution de ce problème."
                );
                decision.setTextColor(
                        getResources().getColor(R.color.deep_olive)
                );
            } else if ("CONTESTEE".equals(validation)) {
                decision.setText(
                        "Vous avez contesté la résolution de ce problème."
                );
                decision.setTextColor(
                        getResources().getColor(R.color.text_secondary)
                );
            } else {
                decision.setText("Réponse enregistrée : " + validation);
                decision.setTextColor(
                        getResources().getColor(R.color.text_secondary)
                );
            }

            decision.setTextSize(14);
            decision.setPadding(0, 4, 0, 0);
            card.addView(decision);
        }
    }

    private Button creerBouton(String texte) {

        Button button = new Button(this);
        button.setText(texte);
        button.setTextColor(getResources().getColor(R.color.white));
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setBackgroundResource(R.drawable.btnstyle);

        return button;
    }

    // SEND DECISION TO BACKEND
    private void envoyerValidation(
            long idSignalement,
            String decision,
            Button btnConfirmer,
            Button btnContester) {

        btnConfirmer.setEnabled(false);
        btnContester.setEnabled(false);

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        BASE_URL + "/api/signalements/"
                                + idSignalement
                                + "/validation-resolution"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("PUT");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                JSONObject request = new JSONObject();
                request.put("idCitoyen", idCitoyen);
                request.put("validationResolution", decision);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(
                            request.toString().getBytes(StandardCharsets.UTF_8)
                    );
                }

                int responseCode = connection.getResponseCode();

                if (responseCode >= 200 && responseCode < 300) {

                    runOnUiThread(() -> {

                        String message = decision.equals("CONFIRMEE")
                                ? "Vous avez confirmé la résolution."
                                : "Votre contestation a été enregistrée.";

                        Toast.makeText(
                                MySignalementsActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        chargerSignalements();
                    });

                } else {

                    InputStream errorStream = connection.getErrorStream();

                    String error = errorStream != null
                            ? lireReponse(errorStream)
                            : "Erreur lors de l'enregistrement.";

                    runOnUiThread(() -> {
                        btnConfirmer.setEnabled(true);
                        btnContester.setEnabled(true);

                        Toast.makeText(
                                MySignalementsActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            } catch (Exception e) {

                runOnUiThread(() -> {
                    btnConfirmer.setEnabled(true);
                    btnContester.setEnabled(true);

                    Toast.makeText(
                            MySignalementsActivity.this,
                            "Erreur de connexion au serveur.",
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // LOAD REPORT PHOTO
    private void chargerImage(String cheminPhoto, ImageView imageView) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                String imageUrl = cheminPhoto.startsWith("http")
                        ? cheminPhoto
                        : BASE_URL + cheminPhoto;

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {

                    Bitmap bitmap = BitmapFactory.decodeStream(
                            connection.getInputStream()
                    );

                    if (bitmap != null) {
                        runOnUiThread(() ->
                                imageView.setImageBitmap(bitmap)
                        );
                    }
                }

            } catch (Exception e) {
                // Photo loading failure does not block the report.
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) (
                dp * getResources().getDisplayMetrics().density
        );
    }

    private void afficherMessage(String message) {
        runOnUiThread(() ->
                Toast.makeText(
                        MySignalementsActivity.this,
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