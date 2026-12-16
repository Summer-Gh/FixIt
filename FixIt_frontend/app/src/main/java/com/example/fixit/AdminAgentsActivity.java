package com.example.fixit;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminAgentsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private LinearLayout containerAgents;
    private TextView txtChargement;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_agents);

        containerAgents = findViewById(R.id.containerAgents);
        txtChargement = findViewById(R.id.txtChargement);

        TextView btnRetour = findViewById(R.id.btnRetour);
        Button btnActualiser = findViewById(R.id.btnActualiser);
        Button btnAjouterAgent = findViewById(R.id.btnAjouterAgent);

        btnRetour.setOnClickListener(v -> finish());

        btnActualiser.setOnClickListener(v -> chargerAgents());

        btnAjouterAgent.setOnClickListener(v -> afficherDialogueCreation());

        chargerAgents();
    }

    // ---------------------------------------------------------
    // CHARGER LES AGENTS
    // ---------------------------------------------------------

    private void chargerAgents() {

        txtChargement.setVisibility(View.VISIBLE);
        txtChargement.setText("Chargement des agents...");

        containerAgents.removeAllViews();

        executor.execute(() -> {

            try {

                JSONArray agents = getAgents();

                runOnUiThread(() -> afficherAgents(agents));

            } catch (Exception e) {

                runOnUiThread(() -> {

                    txtChargement.setVisibility(View.VISIBLE);

                    txtChargement.setText(
                            "Impossible de charger les agents."
                    );

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private JSONArray getAgents() throws Exception {

        URL url = new URL(BASE_URL + "/api/agents");

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int responseCode = connection.getResponseCode();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream()
                )
        );

        StringBuilder response = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        connection.disconnect();

        if (responseCode < 200 || responseCode >= 300) {
            throw new Exception("Erreur serveur : " + response);
        }

        return new JSONArray(response.toString());
    }

    // ---------------------------------------------------------
    // AFFICHER LES AGENTS
    // ---------------------------------------------------------

    private void afficherAgents(JSONArray agents) {

        containerAgents.removeAllViews();
        txtChargement.setVisibility(View.GONE);

        if (agents.length() == 0) {

            txtChargement.setVisibility(View.VISIBLE);

            txtChargement.setText(
                    "Aucun agent enregistré pour le moment."
            );

            return;
        }

        for (int i = 0; i < agents.length(); i++) {

            JSONObject agent = agents.optJSONObject(i);

            if (agent != null) {
                ajouterCarteAgent(agent);
            }
        }
    }

    private void ajouterCarteAgent(JSONObject agent) {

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

        String nom = agent.optString("nom", "Agent");
        String email = agent.optString("email", "Email non disponible");

        TextView txtNom = new TextView(this);

        txtNom.setText(nom);
        txtNom.setTextColor(getColor(R.color.deep_olive));
        txtNom.setTextSize(18);
        txtNom.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView txtRole = creerTexte("Agent FixIt");

        TextView txtEmail = creerTexte("Email : " + email);

        card.addView(txtNom);
        card.addView(txtRole);
        card.addView(txtEmail);

        containerAgents.addView(card);
    }

    private TextView creerTexte(String contenu) {

        TextView textView = new TextView(this);

        textView.setText(contenu);
        textView.setTextColor(getColor(R.color.text_secondary));
        textView.setTextSize(14);
        textView.setPadding(0, 8, 0, 4);

        return textView;
    }

    // ---------------------------------------------------------
    // DIALOGUE DE CREATION D'UN AGENT
    // ---------------------------------------------------------

    private void afficherDialogueCreation() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 12, 24, 0);

        EditText inputNom = new EditText(this);
        inputNom.setHint("Nom complet");
        inputNom.setSingleLine(true);

        EditText inputEmail = new EditText(this);
        inputEmail.setHint("Adresse email");
        inputEmail.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );
        inputEmail.setSingleLine(true);

        EditText inputMotDePasse = new EditText(this);
        inputMotDePasse.setHint("Mot de passe");
        inputMotDePasse.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        inputMotDePasse.setSingleLine(true);

        layout.addView(inputNom);
        layout.addView(inputEmail);
        layout.addView(inputMotDePasse);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Créer un agent")
                .setMessage("Renseignez les informations du nouvel agent.")
                .setView(layout)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Créer", null)
                .create();

        dialog.setOnShowListener(d -> {

            Button btnCreer = dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            );

            btnCreer.setOnClickListener(v -> {

                String nom = inputNom.getText().toString().trim();
                String email = inputEmail.getText().toString().trim();
                String motDePasse =
                        inputMotDePasse.getText().toString().trim();

                if (nom.isEmpty() || email.isEmpty() || motDePasse.isEmpty()) {

                    Toast.makeText(
                            this,
                            "Veuillez remplir tous les champs.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                if (!android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email).matches()) {

                    Toast.makeText(
                            this,
                            "Veuillez saisir une adresse email valide.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                if (motDePasse.length() < 6) {

                    Toast.makeText(
                            this,
                            "Le mot de passe doit contenir au moins 6 caractères.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                dialog.dismiss();

                creerAgent(nom, email, motDePasse);
            });
        });

        dialog.show();
    }

    // ---------------------------------------------------------
    // ENVOYER LA CREATION AU BACKEND
    // ---------------------------------------------------------

    private void creerAgent(
            String nom,
            String email,
            String motDePasse
    ) {

        txtChargement.setVisibility(View.VISIBLE);
        txtChargement.setText("Création de l'agent...");

        executor.execute(() -> {

            try {

                JSONObject body = new JSONObject();

                body.put("nom", nom);
                body.put("email", email);
                body.put("motDePasse", motDePasse);

                JSONObject response = envoyerRequeteCreation(body);

                runOnUiThread(() -> {

                    Toast.makeText(
                            this,
                            response.optString(
                                    "message",
                                    "Agent créé avec succès."
                            ),
                            Toast.LENGTH_LONG
                    ).show();

                    chargerAgents();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    txtChargement.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private JSONObject envoyerRequeteCreation(JSONObject body)
            throws Exception {

        URL url = new URL(BASE_URL + "/api/agents");

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        connection.setRequestProperty(
                "Content-Type",
                "application/json"
        );

        connection.setDoOutput(true);

        OutputStream outputStream = connection.getOutputStream();

        outputStream.write(body.toString().getBytes("UTF-8"));
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        responseCode >= 200 && responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream()
                )
        );

        StringBuilder response = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        connection.disconnect();

        JSONObject result;

        try {
            result = new JSONObject(response.toString());
        } catch (Exception e) {
            result = new JSONObject();
        }

        if (responseCode < 200 || responseCode >= 300) {

            throw new Exception(
                    result.optString(
                            "error",
                            "Erreur lors de la création de l'agent."
                    )
            );
        }

        return result;
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        executor.shutdown();
    }
}