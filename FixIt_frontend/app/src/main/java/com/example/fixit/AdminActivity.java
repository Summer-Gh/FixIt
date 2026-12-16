package com.example.fixit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    private TextView txtWelcome;
    private TextView txtSignalements;
    private TextView txtStatistiques;
    private TextView txtNotifications;
    private TextView txtAgents;
    private TextView txtDeconnexion;

    private long idAdministrateur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        txtWelcome = findViewById(R.id.txtWelcome);
        txtSignalements = findViewById(R.id.txtSignalements);
        txtStatistiques = findViewById(R.id.txtStatistiques);
        txtNotifications = findViewById(R.id.txtNotifications);
        txtAgents = findViewById(R.id.txtAgents);
        txtDeconnexion = findViewById(R.id.txtDeconnexion);

        String nom = getIntent().getStringExtra("nom");

        if (nom != null && !nom.isEmpty()) {
            txtWelcome.setText("Bonjour, " + nom + " !");
        }

        idAdministrateur = getIntent().getLongExtra("id", -1);

        if (idAdministrateur == -1) {
            idAdministrateur = getIntent().getIntExtra("id", -1);
        }

        txtSignalements.setOnClickListener(v -> {
            ouvrirActivite(AdminSignalementsActivity.class);
        });

        txtStatistiques.setOnClickListener(v -> {
            ouvrirActivite(StatistiquesActivity.class);
        });

        txtAgents.setOnClickListener(v -> {
            ouvrirActivite(AdminAgentsActivity.class);
        });

        txtNotifications.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminActivity.this,
                    NotificationsActivity.class
            );

            intent.putExtra("id", idAdministrateur);
            startActivity(intent);
        });

        txtDeconnexion.setOnClickListener(v -> confirmerDeconnexion());
    }

    private void ouvrirActivite(Class<?> destination) {

        Intent intent = new Intent(AdminActivity.this, destination);

        intent.putExtra("nom",
                getIntent().getStringExtra("nom"));

        intent.putExtra("id", idAdministrateur);

        startActivity(intent);
    }

    private void confirmerDeconnexion() {

        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setNegativeButton("Annuler", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Se déconnecter", (dialog, which) -> {

                    Toast.makeText(
                            AdminActivity.this,
                            "Déconnexion réussie",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            AdminActivity.this,
                            MainActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .show();
    }
}