package com.palomagb.petcaretracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView textNombreUsuario;
    private TextView textEmailUsuario;
    private Button botonCerrarSesion;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // menú
        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        mAuth = FirebaseAuth.getInstance();

        textNombreUsuario = findViewById(R.id.textNombreUsuario);
        textEmailUsuario = findViewById(R.id.textEmailUsuario);
        botonCerrarSesion = findViewById(R.id.botonCerrarSesion);

        // se obtiene usuario actual y carga datos
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String nombre = currentUser.getDisplayName();
            String email = currentUser.getEmail();

            if (nombre != null && !nombre.isEmpty()) {
                textNombreUsuario.setText(getString(R.string.welcome_user, nombre));
            } else {
                textNombreUsuario.setText(R.string.greeting_default);
            }
            textEmailUsuario.setText(email);
        }

        TextView tvLabelActividades = findViewById(R.id.tv_label_actividades);
        TextView tvContadorActividades = findViewById(R.id.tv_contador_actividades);

        String petNameExtra = getIntent().getStringExtra("EXTRA_PET_NAME");
        int activityCountExtra = getIntent().getIntExtra("EXTRA_ACTIVITY_COUNT", -1);

        if (petNameExtra != null && !petNameExtra.isEmpty()) {
            tvLabelActividades.setText(getString(R.string.label_actividades_mascota, petNameExtra));
        } else if (currentUser != null) {
            FirebaseFirestore.getInstance()
                    .collection("Mascotas").document(currentUser.getUid()).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            String nombreMascota = task.getResult().getString("nombre");
                            String nombreMostrar = (nombreMascota != null && !nombreMascota.isEmpty())
                                    ? nombreMascota
                                    : getString(R.string.pet_default_label);
                            tvLabelActividades.setText(getString(R.string.label_actividades_mascota, nombreMostrar));
                        }
                    });
        }

        if (activityCountExtra >= 0) {
            tvContadorActividades.setText(String.valueOf(activityCountExtra));
        }

        Switch switchNotificaciones = findViewById(R.id.switch_notificaciones);
        Switch switchTips = findViewById(R.id.switch_tips);
        Switch switchAlimentacion = findViewById(R.id.switch_alimentacion);
        Switch switchMedicacion = findViewById(R.id.switch_medicacion);

        String prefsName = (currentUser != null) ? "PetCarePrefs_" + currentUser.getUid() : "PetCarePrefs";
        SharedPreferences preferences = getSharedPreferences(prefsName, MODE_PRIVATE);

        // cargar estado guardado antes de activar los listeners
        switchNotificaciones.setChecked(preferences.getBoolean("pref_notificaciones", false));
        switchTips.setChecked(preferences.getBoolean("pref_tips", false));
        switchAlimentacion.setChecked(preferences.getBoolean("pref_alimentacion", false));
        switchMedicacion.setChecked(preferences.getBoolean("pref_medicacion", false));

        // guardar cada vez que el usuario cambia un switch
        switchNotificaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("pref_notificaciones", isChecked).apply();
            Toast.makeText(this, isChecked ? R.string.toast_hydration_on : R.string.toast_hydration_off, Toast.LENGTH_SHORT).show();
        });

        switchTips.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("pref_tips", isChecked).apply();
            Toast.makeText(this, isChecked ? R.string.toast_tips_on : R.string.toast_tips_off, Toast.LENGTH_SHORT).show();
        });

        switchAlimentacion.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("pref_alimentacion", isChecked).apply();
            Toast.makeText(this, isChecked ? R.string.toast_food_on : R.string.toast_food_off, Toast.LENGTH_SHORT).show();
        });

        switchMedicacion.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("pref_medicacion", isChecked).apply();
            Toast.makeText(this, isChecked ? R.string.toast_meds_on : R.string.toast_meds_off, Toast.LENGTH_SHORT).show();
        });


        // botón de cerrar sesión
        botonCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // flecha para volver
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        if (id == R.id.action_mi_mascota) {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_perfil) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}