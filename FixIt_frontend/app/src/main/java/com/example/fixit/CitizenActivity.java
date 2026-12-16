package com.example.fixit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CitizenActivity extends AppCompatActivity {

    TextView txtWelcome;
    TextView btnDeclare;
    TextView txtMyReports;
    TextView txtNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen);

        txtWelcome = findViewById(R.id.txtWelcome);
        btnDeclare = findViewById(R.id.btnDeclare);
        txtMyReports = findViewById(R.id.txtMyReports);
        txtNotifications = findViewById(R.id.txtNotifications);

        String nom = getIntent().getStringExtra("nom");

        if (nom != null && !nom.isEmpty()) {
            txtWelcome.setText("Bonjour, " + nom + " !");
        }

        long id = getIntent().getLongExtra("id", -1);

        if (id == -1) {
            id = getIntent().getIntExtra("id", -1);
        }

        final long idCitoyen = id;

        btnDeclare.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CitizenActivity.this,
                    CreateSignalementActivity.class
            );

            intent.putExtra("id", idCitoyen);
            startActivity(intent);
        });

        txtMyReports.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CitizenActivity.this,
                    MySignalementsActivity.class
            );

            intent.putExtra("id", idCitoyen);
            startActivity(intent);
        });

        txtNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CitizenActivity.this,
                    NotificationsActivity.class
            );

            intent.putExtra("id", idCitoyen);
            startActivity(intent);
        });
    }
}