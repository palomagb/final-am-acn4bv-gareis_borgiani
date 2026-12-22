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
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText editNombre, editCorreo, editPassword;
    private Button botonRegistrar;
    private TextView textVolverLogin;
    private ProgressBar barraProgreso;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        editNombre = findViewById(R.id.editNombre);
        editCorreo = findViewById(R.id.editCorreoReg);
        editPassword = findViewById(R.id.editPasswordReg);
        botonRegistrar = findViewById(R.id.botonRegistrar);
        textVolverLogin = findViewById(R.id.textVolverLogin);
        barraProgreso = findViewById(R.id.barraProgresoReg);

        botonRegistrar.setOnClickListener(v -> registrarUsuario());
        textVolverLogin.setOnClickListener(v -> finish());
    }

    private void registrarUsuario() {
        String nombre = editNombre.getText().toString().trim();
        String correo = editCorreo.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.toast_complete_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, R.string.toast_password_min_length, Toast.LENGTH_SHORT).show();
            return;
        }

        barraProgreso.setVisibility(View.VISIBLE);
        botonRegistrar.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(correo, password)
                .addOnCompleteListener(this, task -> {
                    barraProgreso.setVisibility(View.GONE);
                    botonRegistrar.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null) {
                            UserProfileChangeRequest profileUpdates =
                                    new UserProfileChangeRequest.Builder()
                                            .setDisplayName(nombre)
                                            .build();

                            user.updateProfile(profileUpdates).addOnCompleteListener(taskUpdate -> {
                                FirebaseFirestore db = FirebaseFirestore.getInstance();

                                Map<String, Object> usuarioMap = new HashMap<>();
                                usuarioMap.put("uid", user.getUid());
                                usuarioMap.put("nombre", nombre);
                                usuarioMap.put("email", correo);

                                db.collection("Usuarios").document(user.getUid())
                                        .set(usuarioMap)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(RegisterActivity.this, R.string.toast_register_success, Toast.LENGTH_SHORT).show();

                                            Intent intent = new Intent(RegisterActivity.this, SetupPetActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(RegisterActivity.this, getString(R.string.toast_save_user_error, e.getMessage()), Toast.LENGTH_SHORT).show();
                                        });
                            });
                        }
                    } else {
                        String errorMsg = (task.getException() != null) ? task.getException().getMessage() : "";
                        Toast.makeText(RegisterActivity.this, getString(R.string.toast_register_error, errorMsg), Toast.LENGTH_LONG).show();
                    }
                });
    }
}