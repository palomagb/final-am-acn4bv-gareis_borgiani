package com.palomagb.petcaretracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.TextUtils;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.palomagb.petcaretracker.model.ActividadMascota;
import com.palomagb.petcaretracker.model.PetTip;
import com.palomagb.petcaretracker.network.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerHistorial, cardApiTip;
    private TextView tvNombreMascota, tvDisplayEdad, tvDisplayPeso, tvDisplayEspecie, tvDisplayGenero, tvApiTip, tvRecordatoriosActivos;
    private Button btnComida, btnAgua, btnPaseo, btnJuego, btnHigiene, btnMedicacion;
    private ImageView ivFoto;

    private String especieActual = "general";
    private final List<PetTip> tipsCargados = new ArrayList<>();
    private int tipIndex = 0;
    private String especieFotoCargada = "";

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // menú
        Toolbar toolbar = findViewById(R.id.toolbar_main);
        toolbar.inflateMenu(R.menu.menu_main);

        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.action_logout) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                return true;

            } else if (id == R.id.action_perfil) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("EXTRA_PET_NAME", tvNombreMascota.getText().toString());
                intent.putExtra("EXTRA_PET_SPECIES", tvDisplayEspecie.getText().toString());
                int count = containerHistorial.getChildCount();
                if (count == 1) {
                    TextView first = (TextView) containerHistorial.getChildAt(0);
                    if (first.getText().toString().equals(getString(R.string.msg_empty_history))) {
                        count = 0;
                    }
                }
                intent.putExtra("EXTRA_ACTIVITY_COUNT", count);
                startActivity(intent);
                return true;
            }
            return false;
        });

        containerHistorial = findViewById(R.id.container_historial);

        btnComida = findViewById(R.id.btn_comida);
        btnAgua = findViewById(R.id.btn_agua);
        btnPaseo = findViewById(R.id.btn_paseo);
        btnJuego = findViewById(R.id.btn_juego);
        btnHigiene = findViewById(R.id.btn_higiene);
        btnMedicacion = findViewById(R.id.btn_medicacion);

        tvNombreMascota = findViewById(R.id.tv_nombre_mascota);
        tvDisplayEdad = findViewById(R.id.tv_display_edad);
        tvDisplayPeso = findViewById(R.id.tv_display_peso);
        tvDisplayEspecie = findViewById(R.id.tv_display_especie);
        tvDisplayGenero = findViewById(R.id.tv_display_genero);
        tvApiTip = findViewById(R.id.tv_api_tip);
        cardApiTip = findViewById(R.id.card_api_tip);
        tvRecordatoriosActivos = findViewById(R.id.tv_recordatorios_activos);

        ivFoto = findViewById(R.id.iv_foto_mascota);
        ivFoto.setClipToOutline(true);

        findViewById(R.id.fab_edit_profile).setOnClickListener(v -> mostrarDialogoEdicion());
        findViewById(R.id.btn_nuevo_tip).setOnClickListener(v -> mostrarSiguienteTip());

        configurarBotones();
        cargarDatos();
        cargarDatosDeFirebase();
        cargarHistorialDeFirestore();
        cargarTipsDesdeApi();

        ScrollView mainScroll = findViewById(R.id.main_scroll);
        ScrollView historyScroll = findViewById(R.id.scroll_historial);

        historyScroll.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                mainScroll.requestDisallowInterceptTouchEvent(true);
            }
            v.performClick();
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarPreferencias();
    }

    private void aplicarPreferencias() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String prefsName = (user != null) ? "PetCarePrefs_" + user.getUid() : "PetCarePrefs";
        SharedPreferences preferences = getSharedPreferences(prefsName, MODE_PRIVATE);

        boolean mostrarTips = preferences.getBoolean("pref_tips", true);
        cardApiTip.setVisibility(mostrarTips ? View.VISIBLE : View.GONE);

        List<String> activos = new ArrayList<>();
        if (preferences.getBoolean("pref_alimentacion", false)) {
            activos.add(getString(R.string.rem_alimentacion));
        }
        if (preferences.getBoolean("pref_notificaciones", false)) {
            activos.add(getString(R.string.rem_hidratacion));
        }
        if (preferences.getBoolean("pref_medicacion", false)) {
            activos.add(getString(R.string.rem_medicacion));
        }

        if (activos.isEmpty()) {
            tvRecordatoriosActivos.setVisibility(View.GONE);
        } else {
            String lista = TextUtils.join(" · ", activos);
            tvRecordatoriosActivos.setText(getString(R.string.banner_recordatorios_activos, lista));
            tvRecordatoriosActivos.setVisibility(View.VISIBLE);
        }
    }

    private void configurarBotones() {
        btnComida.setOnClickListener(v -> registrarActividad(getString(R.string.log_comida)));
        btnAgua.setOnClickListener(v -> registrarActividad(getString(R.string.log_agua)));
        btnPaseo.setOnClickListener(v -> registrarActividad(getString(R.string.log_paseo)));
        btnJuego.setOnClickListener(v -> registrarActividad(getString(R.string.log_juego)));
        btnHigiene.setOnClickListener(v -> registrarActividad(getString(R.string.log_higiene)));
        btnMedicacion.setOnClickListener(v -> registrarActividad(getString(R.string.log_medicacion)));
    }

    private void registrarActividad(String actividad) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("America/Argentina/Cordoba"));
        String horaActual = sdf.format(new Date());

        if (containerHistorial.getChildCount() == 1) {
            TextView vistaHija = (TextView) containerHistorial.getChildAt(0);
            if (vistaHija.getText().toString().equals(getString(R.string.msg_empty_history))) {
                containerHistorial.removeAllViews();
            }
        }

        TextView nuevoItem = new TextView(this);
        nuevoItem.setText(getString(R.string.log_entry_format, horaActual, actividad));
        nuevoItem.setTextColor(ContextCompat.getColor(this, R.color.black));

        float textSizePx = getResources().getDimension(R.dimen.text_size_history);
        float density = getResources().getDisplayMetrics().density;
        nuevoItem.setTextSize(textSizePx / density);

        nuevoItem.setPadding(0, 8, 0, 8);
        containerHistorial.addView(nuevoItem, 0);

        guardarDatos();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            ActividadMascota item = new ActividadMascota(horaActual, actividad, System.currentTimeMillis());
            FirebaseFirestore.getInstance()
                    .collection("Mascotas").document(user.getUid())
                    .collection("Actividades")
                    .add(item);
        }
        Toast.makeText(this, R.string.toast_actividad_registrada, Toast.LENGTH_SHORT).show();
    }

    private void guardarDatos() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String prefsName = (user != null) ? "PetCarePrefs_" + user.getUid() : "PetCarePrefs";

        SharedPreferences preferences = getSharedPreferences(prefsName, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < containerHistorial.getChildCount(); i++) {
            TextView tv = (TextView) containerHistorial.getChildAt(i);
            String texto = tv.getText().toString();

            if (!texto.equals(getString(R.string.msg_empty_history))) {
                sb.append(texto);
                if (i < containerHistorial.getChildCount() - 1) sb.append("\n");
            }
        }

        editor.putString("historial", sb.toString());
        editor.putString("edad", tvDisplayEdad.getText().toString());
        editor.putString("peso", tvDisplayPeso.getText().toString());
        editor.apply();
    }

    private void cargarDatos() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String prefsName = (user != null) ? "PetCarePrefs_" + user.getUid() : "PetCarePrefs";

        SharedPreferences preferences = getSharedPreferences(prefsName, MODE_PRIVATE);

        tvNombreMascota.setText(getString(R.string.pet_name_default));
        tvDisplayEdad.setText(preferences.getString("edad", getString(R.string.label_edad)));
        tvDisplayPeso.setText(preferences.getString("peso", getString(R.string.label_peso)));

        String historialGuardado = preferences.getString("historial", "");
        containerHistorial.removeAllViews();

        if (historialGuardado.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText(getString(R.string.msg_empty_history));
            tvVacio.setTextColor(ContextCompat.getColor(this, R.color.black));
            float textSizePx = getResources().getDimension(R.dimen.text_size_history);
            tvVacio.setTextSize(textSizePx / getResources().getDisplayMetrics().density);
            containerHistorial.addView(tvVacio);
        } else {
            String[] registros = historialGuardado.split("\n");
            for (String registro : registros) {
                if (!registro.trim().isEmpty()) {
                    TextView tv = new TextView(this);
                    tv.setText(registro);
                    tv.setTextColor(ContextCompat.getColor(this, R.color.black));
                    float textSizePx = getResources().getDimension(R.dimen.text_size_history);
                    tv.setTextSize(textSizePx / getResources().getDisplayMetrics().density);
                    tv.setPadding(0, 8, 0, 8);
                    containerHistorial.addView(tv);
                }
            }
        }
    }

    private void mostrarDialogoEdicion() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String nombreActual = tvNombreMascota.getText().toString();
        String titulo = String.format(getString(R.string.dialog_edit_title), nombreActual);
        builder.setTitle(titulo);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) getResources().getDimension(R.dimen.padding_inner_data);
        layout.setPadding(padding, padding / 2, padding, padding / 4);

        final EditText inputEdad = new EditText(this);
        inputEdad.setHint(getString(R.string.hint_edad));
        inputEdad.setInputType(InputType.TYPE_CLASS_NUMBER);
        String edadActual = tvDisplayEdad.getText().toString().replaceAll("[^0-9]", "");
        inputEdad.setText(edadActual);
        layout.addView(inputEdad);

        final EditText inputPeso = new EditText(this);
        inputPeso.setHint(getString(R.string.hint_peso));
        inputPeso.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        String pesoActual = tvDisplayPeso.getText().toString().replace("Peso: ", "").replace(" kg", "");
        inputPeso.setText(pesoActual);
        layout.addView(inputPeso);

        builder.setView(layout);

        builder.setPositiveButton(getString(R.string.btn_save), (dialog, which) -> {
            String nuevaEdad = inputEdad.getText().toString().trim();
            String nuevoPeso = inputPeso.getText().toString().trim();

            if (!nuevaEdad.isEmpty()) {
                tvDisplayEdad.setText(getString(R.string.display_edad_format, nuevaEdad));
            }
            if (!nuevoPeso.isEmpty()) {
                tvDisplayPeso.setText(getString(R.string.display_peso_format, nuevoPeso));
            }
            guardarDatos();
            actualizarMascotaEnFirestore(nuevaEdad, nuevoPeso);
        });

        builder.setNegativeButton(getString(R.string.btn_cancel), null);
        builder.show();
    }

    private void actualizarMascotaEnFirestore(String nuevaEdad, String nuevoPeso) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> updates = new HashMap<>();
        if (!nuevaEdad.isEmpty()) updates.put("edad", nuevaEdad);
        if (!nuevoPeso.isEmpty()) updates.put("peso", nuevoPeso);
        if (updates.isEmpty()) return;

        FirebaseFirestore.getInstance()
                .collection("Mascotas").document(user.getUid())
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, R.string.toast_datos_actualizados, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.toast_error_actualizar, Toast.LENGTH_SHORT).show());
    }

    private void cargarDatosDeFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            db.collection("Mascotas").document(user.getUid()).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            String nombre = task.getResult().getString("nombre");
                            String especie = task.getResult().getString("especie");
                            String edad = task.getResult().getString("edad");
                            String peso = task.getResult().getString("peso");
                            String genero = task.getResult().getString("genero");

                            if (nombre != null) tvNombreMascota.setText(nombre);
                            if (especie != null) {
                                tvDisplayEspecie.setText(getString(R.string.display_especie_format, especie));
                                especieActual = normalizarEspecie(especie);
                                actualizarTipYFoto();
                            }
                            if (edad != null) tvDisplayEdad.setText(getString(R.string.display_edad_format, edad));
                            if (peso != null) tvDisplayPeso.setText(getString(R.string.display_peso_format, peso));
                            if (genero != null) tvDisplayGenero.setText(getString(R.string.display_genero_format, genero));

                            guardarDatos();
                        }
                    });
        }
    }

    private void cargarHistorialDeFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("Mascotas").document(user.getUid())
                .collection("Actividades")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) return;
                    containerHistorial.removeAllViews();
                    float textSizeSp = getResources().getDimension(R.dimen.text_size_history)
                            / getResources().getDisplayMetrics().density;

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        ActividadMascota act = doc.toObject(ActividadMascota.class);
                        if (act != null) {
                            TextView tv = new TextView(this);
                            tv.setText(getString(R.string.log_entry_format, act.getHora(), act.getDescripcion()));
                            tv.setTextColor(ContextCompat.getColor(this, R.color.black));
                            tv.setTextSize(textSizeSp);
                            tv.setPadding(0, 8, 0, 8);
                            containerHistorial.addView(tv);
                        }
                    }
                    guardarDatos();
                });
    }

    private void cargarTipsDesdeApi() {
        tvApiTip.setText(R.string.loading_tip);
        RetrofitClient.getApi().getTips().enqueue(new Callback<List<PetTip>>() {
            @Override
            public void onResponse(Call<List<PetTip>> call, Response<List<PetTip>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    tipsCargados.clear();
                    tipsCargados.addAll(response.body());
                    actualizarTipYFoto();
                } else {
                    tvApiTip.setText(R.string.error_tip);
                }
            }

            @Override
            public void onFailure(Call<List<PetTip>> call, Throwable t) {
                tvApiTip.setText(R.string.error_tip);
                Toast.makeText(MainActivity.this, R.string.error_tip, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String normalizarEspecie(String especie) {
        String e = especie.toLowerCase(Locale.ROOT);
        if (e.contains("perr") || e.contains("canin")) return "perro";
        if (e.contains("gat") || e.contains("felin")) return "gato";
        if (e.contains("conej")) return "conejo";
        if (e.contains("ave") || e.contains("paj") || e.contains("loro")) return "ave";
        return "general";
    }

    private List<PetTip> filtrarTipsPorEspecie() {
        List<PetTip> filtrados = new ArrayList<>();
        for (PetTip t : tipsCargados) {
            if (especieActual.equalsIgnoreCase(t.getEspecie()) || "general".equalsIgnoreCase(t.getEspecie())) {
                filtrados.add(t);
            }
        }
        return filtrados.isEmpty() ? tipsCargados : filtrados;
    }

    private void actualizarTipYFoto() {
        if (tipsCargados.isEmpty() || isFinishing() || isDestroyed()) return;
        List<PetTip> lista = filtrarTipsPorEspecie();
        PetTip actual = lista.get(tipIndex % lista.size());
        tvApiTip.setText(actual.getTip());

        // Carga la foto con Glide una sola vez para la especie de la mascota
        if (!especieActual.equals(especieFotoCargada)) {
            String urlFoto = null;
            for (PetTip t : lista) {
                if (especieActual.equalsIgnoreCase(t.getEspecie())
                        && t.getImagenUrl() != null && !t.getImagenUrl().isEmpty()) {
                    urlFoto = t.getImagenUrl();
                    break;
                }
            }
            if (urlFoto == null && actual.getImagenUrl() != null && !actual.getImagenUrl().isEmpty()) {
                urlFoto = actual.getImagenUrl();
            }

            if (urlFoto != null) {
                Glide.with(this)
                        .load(urlFoto)
                        .placeholder(R.drawable.img_generica)
                        .error(R.drawable.img_generica)
                        .into(ivFoto);
                especieFotoCargada = especieActual;
            }
        }
    }

    private void mostrarSiguienteTip() {
        if (tipsCargados.isEmpty()) {
            cargarTipsDesdeApi();
            return;
        }
        tipIndex++;
        actualizarTipYFoto();
    }
}