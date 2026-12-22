package com.palomagb.petcaretracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText editCorreo, editPassword;
    private Button botonLogin;
    private TextView botonRegistro;
    private ProgressBar barraProgreso;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        editCorreo = findViewById(R.id.editCorreo);
        editPassword = findViewById(R.id.editPassword);
        botonLogin = findViewById(R.id.botonLogin);
        botonRegistro = findViewById(R.id.botonRegistro);
        TextView textRecuperar = findViewById(R.id.textRecuperar);
        textRecuperar.setOnClickListener(v -> recuperarContrasena());
        barraProgreso = findViewById(R.id.barraProgreso);

        botonLogin.setOnClickListener(v -> iniciarSesion());

        botonRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void iniciarSesion() {
        String correo = editCorreo.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.toast_complete_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        barraProgreso.setVisibility(View.VISIBLE);
        botonLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(correo, password)
                .addOnCompleteListener(LoginActivity.this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            verificarMascotaYRedirigir(user);
                        }
                    } else {
                        barraProgreso.setVisibility(View.GONE);
                        botonLogin.setEnabled(true);
                        Toast.makeText(LoginActivity.this, R.string.toast_login_error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void verificarMascotaYRedirigir(FirebaseUser user) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Mascotas").document(user.getUid()).get()
                .addOnCompleteListener(taskMascota -> {
                    if (taskMascota.isSuccessful() && taskMascota.getResult() != null && taskMascota.getResult().exists()) {
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(LoginActivity.this, SetupPetActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }
                });
    }

    private void recuperarContrasena() {
        String correo = editCorreo.getText().toString().trim();

        if (correo.isEmpty()) {
            Toast.makeText(this, R.string.toast_enter_email_recover, Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(correo)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, R.string.toast_recover_email_sent, Toast.LENGTH_LONG).show();
                    } else {
                        String errorMsg = (task.getException() != null) ? task.getException().getMessage() : "";
                        Toast.makeText(LoginActivity.this, getString(R.string.toast_recover_email_error, errorMsg), Toast.LENGTH_LONG).show();
                    }
                });
    }
}