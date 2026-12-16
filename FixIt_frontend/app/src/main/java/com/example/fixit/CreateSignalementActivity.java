package com.example.fixit;

import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreateSignalementActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://10.0.2.2:8081";

    private EditText edtTitre;
    private EditText edtDescription;
    private EditText edtLocalisation;
    private Spinner spinnerCategorie;
    private Button btnSubmit;
    private Button btnTakePhoto;
    private ImageView imgPhotoPreview;
    private TextView txtPhotoStatus;

    private ArrayList<Categorie> categories = new ArrayList<>();

    private long idCitoyen;
    private Uri photoUri;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private ActivityResultLauncher<Uri> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_signalement);

        edtTitre = findViewById(R.id.edtTitre);
        edtDescription = findViewById(R.id.edtDescription);
        edtLocalisation = findViewById(R.id.edtLocalisation);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        btnSubmit = findViewById(R.id.btnSubmitSignalement);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        imgPhotoPreview = findViewById(R.id.imgPhotoPreview);
        txtPhotoStatus = findViewById(R.id.txtPhotoStatus);

        idCitoyen = getIntent().getLongExtra("id", -1);

        if (idCitoyen == -1) {
            idCitoyen = getIntent().getIntExtra("id", -1);
        }

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && photoUri != null) {
                        imgPhotoPreview.setImageURI(null);
                        imgPhotoPreview.setImageURI(photoUri);
                        imgPhotoPreview.setVisibility(ImageView.VISIBLE);
                        txtPhotoStatus.setText("Photo prête. Vous pouvez la reprendre si nécessaire.");
                        btnTakePhoto.setText("Reprendre la photo");
                    } else {
                        photoUri = null;
                        imgPhotoPreview.setImageDrawable(null);
                        imgPhotoPreview.setVisibility(ImageView.GONE);
                        txtPhotoStatus.setText("Aucune photo prise.");
                    }
                }
        );

        chargerCategories();

        btnTakePhoto.setOnClickListener(v -> prendrePhoto());
        btnSubmit.setOnClickListener(v -> creerSignalement());
    }

    // OPEN CAMERA
    private void prendrePhoto() {
        try {
            File dossier = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

            if (dossier == null) {
                Toast.makeText(this,
                        "Impossible d'accéder au stockage.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            File fichier = File.createTempFile(
                    "signalement_" + UUID.randomUUID(),
                    ".jpg",
                    dossier
            );

            photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    fichier
            );

            cameraLauncher.launch(photoUri);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Impossible d'ouvrir l'appareil photo.",
                    Toast.LENGTH_LONG).show();
        }
    }

    // GET CATEGORIES
    private void chargerCategories() {
        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + "/api/categories");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int code = connection.getResponseCode();

                if (code == HttpURLConnection.HTTP_OK) {
                    String response = lireReponse(connection.getInputStream());
                    JSONArray jsonArray = new JSONArray(response);

                    ArrayList<Categorie> resultat = new ArrayList<>();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject objet = jsonArray.getJSONObject(i);

                        long id = objet.getLong("idCategorie");
                        String libelle = objet.getString("libelle");

                        resultat.add(new Categorie(id, libelle));
                    }

                    runOnUiThread(() -> {
                        categories.clear();
                        categories.addAll(resultat);

                        ArrayAdapter<Categorie> adapter =
                                new ArrayAdapter<>(
                                        this,
                                        android.R.layout.simple_spinner_item,
                                        categories
                                );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spinnerCategorie.setAdapter(adapter);
                    });

                } else {
                    afficherMessage("Impossible de charger les catégories.");
                }

            } catch (Exception e) {
                afficherMessage("Erreur de connexion aux catégories.");
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // CREATE SIGNALEMENT
    private void creerSignalement() {
        String titre = edtTitre.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        String localisation = edtLocalisation.getText().toString().trim();

        if (titre.isEmpty() || description.isEmpty() || localisation.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez remplir tous les champs.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (photoUri == null) {
            Toast.makeText(this,
                    "Veuillez prendre une photo du problème.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (categories.isEmpty() || spinnerCategorie.getSelectedItem() == null) {
            Toast.makeText(this,
                    "Aucune catégorie disponible.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (idCitoyen == -1) {
            Toast.makeText(this,
                    "Identifiant du citoyen introuvable.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Categorie categorie = (Categorie) spinnerCategorie.getSelectedItem();
        Uri uriPhoto = photoUri;

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Envoi en cours...");

        executor.execute(() -> {
            try {
                // 1. Upload the photo
                String cheminPhoto = envoyerPhoto(uriPhoto);

                // 2. Create the report with the returned photo path
                creerSignalementSurServeur(
                        titre,
                        description,
                        localisation,
                        categorie,
                        cheminPhoto
                );

                runOnUiThread(() -> {
                    Toast.makeText(
                            this,
                            "Signalement envoyé avec succès !",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                });

            } catch (Exception e) {
                afficherMessage("Erreur lors de l'envoi : " + e.getMessage());

                runOnUiThread(() -> {
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText("Envoyer le signalement");
                });
            }
        });
    }

    // UPLOAD PHOTO TO SPRING BOOT
    private String envoyerPhoto(Uri uri) throws Exception {
        String boundary = "----FixItBoundary" + UUID.randomUUID();

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BASE_URL + "/api/signalements/photo");

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);

            connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=" + boundary
            );

            connection.setRequestProperty("Accept", "application/json");

            try (DataOutputStream output =
                         new DataOutputStream(connection.getOutputStream())) {

                output.writeBytes("--" + boundary + "\r\n");
                output.writeBytes(
                        "Content-Disposition: form-data; name=\"photo\"; filename=\"signalement.jpg\"\r\n"
                );
                output.writeBytes("Content-Type: image/jpeg\r\n\r\n");

                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    if (input == null) {
                        throw new Exception("Impossible de lire la photo.");
                    }

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = input.read(buffer)) != -1) {
                        output.write(buffer, 0, bytesRead);
                    }
                }

                output.writeBytes("\r\n");
                output.writeBytes("--" + boundary + "--\r\n");
                output.flush();
            }

            int code = connection.getResponseCode();

            InputStream responseStream =
                    code >= 200 && code < 300
                            ? connection.getInputStream()
                            : connection.getErrorStream();

            String response = responseStream != null
                    ? lireReponse(responseStream)
                    : "";

            if (code != HttpURLConnection.HTTP_OK) {
                throw new Exception("Échec de l'envoi de la photo. Code : " + code
                        + " " + response);
            }

            JSONObject json = new JSONObject(response);
            return json.getString("photo");

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // CREATE REPORT AFTER PHOTO UPLOAD
    private void creerSignalementSurServeur(
            String titre,
            String description,
            String localisation,
            Categorie categorie,
            String cheminPhoto
    ) throws Exception {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BASE_URL + "/api/signalements");

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            connection.setDoOutput(true);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);

            JSONObject json = new JSONObject();

            json.put("titre", titre);
            json.put("description", description);
            json.put("photo", cheminPhoto);
            json.put("localisation", localisation);
            json.put("idCitoyen", idCitoyen);
            json.put("idCategorie", categorie.getId());

            try (OutputStream output = connection.getOutputStream()) {
                output.write(json.toString().getBytes("UTF-8"));
            }

            int code = connection.getResponseCode();

            if (code != HttpURLConnection.HTTP_CREATED) {
                InputStream errorStream = connection.getErrorStream();

                String error = errorStream != null
                        ? lireReponse(errorStream)
                        : "Erreur lors de la création du signalement.";

                throw new Exception(error);
            }

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // READ HTTP RESPONSE
    private String lireReponse(InputStream inputStream) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, "UTF-8")
        );

        StringBuilder result = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();

        return result.toString();
    }

    private void afficherMessage(String message) {
        runOnUiThread(() ->
                Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                ).show()
        );
    }

    // CATEGORY MODEL
    private static class Categorie {
        private final long id;
        private final String libelle;

        public Categorie(long id, String libelle) {
            this.id = id;
            this.libelle = libelle;
        }

        public long getId() {
            return id;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}