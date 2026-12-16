package com.example.fixit;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPassword, edtConfirmPassword;
    private Button btnRegister;
    private TextView btnLogin;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String REGISTER_URL =
            "http://10.0.2.2:8081/api/auth/register";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);

        btnRegister.setOnClickListener(v -> register());

        btnLogin.setOnClickListener(v -> finish());
    }

    private void register() {

        String nom = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();
        String confirmPassword =
                edtConfirmPassword.getText().toString();

        if (nom.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Veuillez remplir tous les champs.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Adresse email invalide.");
            return;
        }

        if (password.length() < 6) {
            edtPassword.setError(
                    "Le mot de passe doit contenir au moins 6 caractères.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError(
                    "Les mots de passe ne correspondent pas.");
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Création du compte...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(REGISTER_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8");

                connection.setRequestProperty(
                        "Accept",
                        "application/json");

                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                JSONObject requestBody = new JSONObject();

                requestBody.put("nom", nom);
                requestBody.put("email", email);
                requestBody.put("motDePasse", password);

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(requestBody.toString()
                            .getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(inputStream));

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                    inputStream.close();
                }

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                runOnUiThread(() -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Créer mon compte");

                    if (responseCode >= 200 && responseCode < 300) {

                        Toast.makeText(RegisterActivity.this,
                                "Compte créé avec succès !",
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(
                                RegisterActivity.this,
                                MainActivity.class);

                        intent.putExtra("email", email);

                        startActivity(intent);
                        finish();

                    } else {

                        String message = jsonResponse.optString(
                                "error",
                                "Une erreur est survenue lors de l'inscription.");

                        Toast.makeText(RegisterActivity.this,
                                message,
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    btnRegister.setEnabled(true);
                    btnRegister.setText("Créer mon compte");

                    Toast.makeText(RegisterActivity.this,
                            "Impossible de contacter le serveur.",
                            Toast.LENGTH_LONG).show();
                });

                e.printStackTrace();

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}