package com.example.fixit;

import android.content.Intent;
import android.os.Bundle;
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

public class MainActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView btnRegister;

    ExecutorService executor = Executors.newSingleThreadExecutor();

    private static final String LOGIN_URL =
            "http://10.0.2.2:8081/api/auth/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Fill email automatically after registration
        String registeredEmail = getIntent().getStringExtra("email");

        if (registeredEmail != null) {
            edtEmail.setText(registeredEmail);
        }

        // Login
        btnLogin.setOnClickListener(v -> login());

        // Navigate to registration
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });
    }

    private void login() {

        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez remplir tous les champs.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(LOGIN_URL);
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

                    btnLogin.setEnabled(true);

                    if (responseCode >= 200 && responseCode < 300) {

                        String nom = jsonResponse.optString("nom");
                        String role = jsonResponse.optString("role");
                        long id = jsonResponse.optLong("id", -1);

                        Intent intent;

                        if (role.equalsIgnoreCase("CITOYEN")) {

                            intent = new Intent(
                                    MainActivity.this,
                                    CitizenActivity.class);

                        } else if (role.equalsIgnoreCase("AGENT")) {

                            intent = new Intent(
                                    MainActivity.this,
                                    AgentActivity.class);

                        } else if (role.equalsIgnoreCase("ADMINISTRATEUR")) {

                            intent = new Intent(
                                    MainActivity.this,
                                    AdminActivity.class);

                        } else {

                            Toast.makeText(MainActivity.this,
                                    "Rôle utilisateur non reconnu.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        intent.putExtra("nom", nom);
                        intent.putExtra("id", id);

                        startActivity(intent);

                    } else {

                        String message = jsonResponse.optString(
                                "error",
                                jsonResponse.optString(
                                        "message",
                                        "Identifiants incorrects."
                                )
                        );

                        Toast.makeText(MainActivity.this,
                                message,
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    btnLogin.setEnabled(true);

                    Toast.makeText(MainActivity.this,
                            "Erreur de connexion au serveur.",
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