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
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminSignalementsActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private LinearLayout containerSignalements;
    private TextView txtChargement;
    private Button btnActifs;
    private Button btnHistorique;

    private long idAdministrateur;

    private boolean afficherHistorique = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private JSONArray agentsDisponibles = new JSONArray();
    private JSONArray interventionsExistantes = new JSONArray();
    private JSONArray tousLesSignalements = new JSONArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_signalements);

        containerSignalements = findViewById(R.id.containerSignalements);
        txtChargement = findViewById(R.id.txtChargement);

        btnActifs = findViewById(R.id.btnActifs);
        btnHistorique = findViewById(R.id.btnHistorique);

        idAdministrateur = getIntent().getLongExtra("id", -1);

        if (idAdministrateur == -1) {
            idAdministrateur = getIntent().getIntExtra("id", -1);
        }

        TextView btnRetour = findViewById(R.id.btnRetour);
        Button btnActualiser = findViewById(R.id.btnActualiser);

        btnRetour.setOnClickListener(v -> finish());

        btnActualiser.setOnClickListener(v -> chargerDonnees());

        btnActifs.setOnClickListener(v -> {
            afficherHistorique = false;
            actualiserAffichage();
        });

        btnHistorique.setOnClickListener(v -> {
            afficherHistorique = true;
            actualiserAffichage();
        });

        chargerDonnees();
    }

    // ---------------------------------------------------------
    // CHARGEMENT DES DONNEES
    // ---------------------------------------------------------

    private void chargerDonnees() {

        txtChargement.setVisibility(View.VISIBLE);
        txtChargement.setText("Chargement des données...");

        containerSignalements.removeAllViews();

        executor.execute(() -> {

            try {
                JSONArray signalements = getArray("/api/signalements");
                JSONArray agents = getArray("/api/agents");
                JSONArray interventions = getArray("/api/interventions");

                runOnUiThread(() -> {

                    tousLesSignalements = signalements;
                    agentsDisponibles = agents;
                    interventionsExistantes = interventions;

                    actualiserAffichage();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    txtChargement.setVisibility(View.VISIBLE);
                    txtChargement.setText(
                            "Impossible de charger les données. Vérifiez la connexion au serveur."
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

    private JSONArray getArray(String endpoint) throws Exception {

        URL url = new URL(BASE_URL + endpoint);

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

    private JSONObject sendRequest(
            String endpoint,
            String method,
            JSONObject body
    ) throws Exception {

        URL url = new URL(BASE_URL + endpoint);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod(method);
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("Content-Type", "application/json");

        if (body != null) {

            connection.setDoOutput(true);

            OutputStream outputStream = connection.getOutputStream();

            outputStream.write(body.toString().getBytes("UTF-8"));
            outputStream.flush();
            outputStream.close();
        }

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

        if (response.length() == 0) {
            return new JSONObject();
        }

        return new JSONObject(response.toString());
    }

    // ---------------------------------------------------------
    // AFFICHAGE ACTIFS / HISTORIQUE
    // ---------------------------------------------------------

    private boolean estTermine(String statut) {

        return "RESOLU".equalsIgnoreCase(statut)
                || "REJETE".equalsIgnoreCase(statut);
    }

    private void actualiserAffichage() {

        containerSignalements.removeAllViews();

        txtChargement.setVisibility(View.GONE);

        btnActifs.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        getColor(
                                afficherHistorique
                                        ? R.color.text_secondary
                                        : R.color.deep_olive
                        )
                )
        );

        btnHistorique.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        afficherHistorique
                                ? getColor(R.color.deep_olive)
                                : getColor(R.color.text_secondary)
                )
        );

        int nombreAffiche = 0;

        for (int i = 0; i < tousLesSignalements.length(); i++) {

            JSONObject signalement =
                    tousLesSignalements.optJSONObject(i);

            if (signalement == null) {
                continue;
            }

            String statut = signalement.optString("statut", "");

            boolean termine = estTermine(statut);

            if (afficherHistorique && !termine) {
                continue;
            }

            if (!afficherHistorique && termine) {
                continue;
            }

            ajouterCarteSignalement(signalement);
            nombreAffiche++;
        }

        if (nombreAffiche == 0) {

            txtChargement.setVisibility(View.VISIBLE);

            if (afficherHistorique) {
                txtChargement.setText(
                        "Aucun signalement dans l'historique pour le moment."
                );
            } else {
                txtChargement.setText(
                        "Aucun signalement actif pour le moment."
                );
            }
        }
    }

    // ---------------------------------------------------------
    // CARTES DES SIGNALEMENTS
    // ---------------------------------------------------------

    private void ajouterCarteSignalement(JSONObject signalement) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundResource(R.drawable.cardstyle);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 18);

        card.setLayoutParams(cardParams);

        long id = signalement.optLong("idSignalement", -1);

        String titre = signalement.optString("titre", "Sans titre");
        String description = signalement.optString(
                "description",
                "Aucune description"
        );

        String statut = signalement.optString("statut", "INCONNU");
        String categorie = signalement.optString(
                "libelleCategorie",
                "Non précisée"
        );

        String localisation = signalement.optString(
                "localisation",
                "Non précisée"
        );

        String date = signalement.optString("dateCreation", "");

        TextView txtTitre = new TextView(this);

        txtTitre.setText(titre);
        txtTitre.setTextColor(getColor(R.color.deep_olive));
        txtTitre.setTextSize(18);
        txtTitre.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView txtCategorie =
                creerTexte("Catégorie : " + categorie);

        TextView txtDescription =
                creerTexte(description);

        TextView txtLocalisation =
                creerTexte("Localisation : " + localisation);

        TextView txtDate =
                creerTexte("Date : " + date);

        TextView txtStatut =
                creerTexte("Statut : " + statut);

        txtStatut.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        card.addView(txtTitre);
        card.addView(txtCategorie);
        card.addView(txtDescription);
        card.addView(txtLocalisation);
        card.addView(txtDate);
        card.addView(txtStatut);

        JSONObject intervention =
                trouverIntervention(id);

        // SIGNALMENT EN ATTENTE : ACCEPTER / REJETER

        if ("EN_ATTENTE".equalsIgnoreCase(statut)) {

            Button btnAccepter = creerBouton("Accepter");
            Button btnRejeter = creerBouton("Rejeter");

            btnAccepter.setOnClickListener(v ->
                    confirmerDecision(id, "ACCEPTE"));

            btnRejeter.setOnClickListener(v ->
                    confirmerDecision(id, "REJETE"));

            card.addView(btnAccepter);
            card.addView(btnRejeter);
        }

        // SIGNALMENT ACCEPTE OU EN COURS

        if ("ACCEPTE".equalsIgnoreCase(statut)
                || "EN_COURS_DE_TRAITEMENT".equalsIgnoreCase(statut)) {

            if (intervention != null) {

                // Une intervention existe déjà :
                // on affiche ses informations, pas le bouton d'assignation.

                long idAgent = intervention.optLong("idAgent", -1);

                String nomAgent = trouverNomAgent(idAgent);

                String datePrevisionnelle = intervention.optString(
                        "datePrevisionnelle",
                        "Non précisée"
                );

                String statutIntervention = intervention.optString(
                        "statut",
                        "INCONNU"
                );

                TextView txtAgent = creerTexte(
                        "Agent assigné : " + nomAgent
                );

                TextView txtDatePrevue = creerTexte(
                        "Date prévue : " + datePrevisionnelle
                );

                TextView txtIntervention = creerTexte(
                        "Statut de l'intervention : " + statutIntervention
                );

                txtAgent.setTypeface(
                        null,
                        android.graphics.Typeface.BOLD
                );

                card.addView(txtAgent);
                card.addView(txtDatePrevue);
                card.addView(txtIntervention);

            } else if ("ACCEPTE".equalsIgnoreCase(statut)) {

                Button btnAssigner = creerBouton("Assigner un agent");

                btnAssigner.setOnClickListener(v ->
                        afficherDialogueAssignation(id));

                card.addView(btnAssigner);
            }
        }

        containerSignalements.addView(card);
    }

    // ---------------------------------------------------------
    // RECHERCHER UNE INTERVENTION EXISTANTE
    // ---------------------------------------------------------

    private JSONObject trouverIntervention(long idSignalement) {

        for (int i = 0; i < interventionsExistantes.length(); i++) {

            JSONObject intervention =
                    interventionsExistantes.optJSONObject(i);

            if (intervention == null) {
                continue;
            }

            long id = intervention.optLong("idSignalement", -1);

            if (id == idSignalement) {
                return intervention;
            }
        }

        return null;
    }

    private String trouverNomAgent(long idAgent) {

        for (int i = 0; i < agentsDisponibles.length(); i++) {

            JSONObject agent = agentsDisponibles.optJSONObject(i);

            if (agent == null) {
                continue;
            }

            long id = agent.optLong("id", -1);

            if (id == -1) {
                id = agent.optLong("idUtilisateur", -1);
            }

            if (id == idAgent) {
                return agent.optString("nom", "Agent");
            }
        }

        return "Agent #" + idAgent;
    }

    // ---------------------------------------------------------
    // ELEMENTS GRAPHIQUES
    // ---------------------------------------------------------

    private TextView creerTexte(String contenu) {

        TextView textView = new TextView(this);

        textView.setText(contenu);
        textView.setTextColor(getColor(R.color.text_secondary));
        textView.setTextSize(14);
        textView.setPadding(0, 8, 0, 4);

        return textView;
    }

    private Button creerBouton(String texte) {

        Button button = new Button(this);

        button.setText(texte);
        button.setTextColor(getColor(R.color.white));

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        getColor(R.color.deep_olive)
                )
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 10, 0, 0);

        button.setLayoutParams(params);

        return button;
    }

    // ---------------------------------------------------------
    // ACCEPTER / REJETER
    // ---------------------------------------------------------

    private void confirmerDecision(long idSignalement, String decision) {

        String message = decision.equals("ACCEPTE")
                ? "Voulez-vous accepter ce signalement ?"
                : "Voulez-vous rejeter ce signalement ?";

        new AlertDialog.Builder(this)
                .setTitle("Confirmer la décision")
                .setMessage(message)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Confirmer", (dialog, which) ->
                        envoyerDecision(idSignalement, decision))
                .show();
    }

    private void envoyerDecision(long idSignalement, String decision) {

        executor.execute(() -> {

            try {

                JSONObject body = new JSONObject();

                body.put("decision", decision);
                body.put("commentaire", "");

                sendRequest(
                        "/api/signalements/" + idSignalement + "/decision",
                        "PUT",
                        body
                );

                runOnUiThread(() -> {

                    Toast.makeText(
                            this,
                            "Décision enregistrée.",
                            Toast.LENGTH_SHORT
                    ).show();

                    chargerDonnees();
                });

            } catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(
                                this,
                                e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // ---------------------------------------------------------
    // ASSIGNATION D'UN AGENT
    // ---------------------------------------------------------

    private void afficherDialogueAssignation(long idSignalement) {

        if (agentsDisponibles.length() == 0) {

            Toast.makeText(
                    this,
                    "Aucun agent disponible.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        ArrayList<String> nomsAgents = new ArrayList<>();
        ArrayList<Long> idsAgents = new ArrayList<>();

        for (int i = 0; i < agentsDisponibles.length(); i++) {

            JSONObject agent = agentsDisponibles.optJSONObject(i);

            if (agent != null) {

                long idAgent = agent.optLong("id", -1);

                if (idAgent == -1) {
                    idAgent = agent.optLong("idUtilisateur", -1);
                }

                if (idAgent != -1) {

                    idsAgents.add(idAgent);

                    nomsAgents.add(
                            agent.optString("nom", "Agent")
                                    + " — "
                                    + agent.optString("email", "")
                    );
                }
            }
        }

        if (nomsAgents.isEmpty()) {

            Toast.makeText(
                    this,
                    "Impossible de récupérer les agents.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String[] choix = nomsAgents.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Choisir un agent")
                .setItems(choix, (dialog, which) ->
                        demanderDateEtCommentaire(
                                idSignalement,
                                idsAgents.get(which)
                        ))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void demanderDateEtCommentaire(
            long idSignalement,
            long idAgent
    ) {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 12, 24, 0);

        EditText inputDate = new EditText(this);

        inputDate.setHint("Date prévue (AAAA-MM-JJ)");
        inputDate.setSingleLine(true);

        EditText inputCommentaire = new EditText(this);

        inputCommentaire.setHint("Commentaire (facultatif)");
        inputCommentaire.setMinLines(2);

        layout.addView(inputDate);
        layout.addView(inputCommentaire);

        new AlertDialog.Builder(this)
                .setTitle("Planifier l'intervention")
                .setView(layout)
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Assigner", (dialog, which) -> {

                    String date = inputDate.getText().toString().trim();

                    String commentaire =
                            inputCommentaire.getText().toString().trim();

                    if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {

                        Toast.makeText(
                                this,
                                "Entrez une date au format AAAA-MM-JJ.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    envoyerAssignation(
                            idSignalement,
                            idAgent,
                            date,
                            commentaire
                    );
                })
                .show();
    }

    private void envoyerAssignation(
            long idSignalement,
            long idAgent,
            String date,
            String commentaire
    ) {

        executor.execute(() -> {

            try {

                JSONObject body = new JSONObject();

                body.put("idSignalement", idSignalement);
                body.put("idAdministrateur", idAdministrateur);
                body.put("idAgent", idAgent);
                body.put("datePrevisionnelle", date);
                body.put("commentaire", commentaire);

                sendRequest(
                        "/api/interventions",
                        "POST",
                        body
                );

                runOnUiThread(() -> {

                    Toast.makeText(
                            this,
                            "Agent assigné avec succès.",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Recharge les interventions :
                    // le bouton d'assignation disparaîtra.

                    chargerDonnees();
                });

            } catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(
                                this,
                                e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        executor.shutdown();
    }
}