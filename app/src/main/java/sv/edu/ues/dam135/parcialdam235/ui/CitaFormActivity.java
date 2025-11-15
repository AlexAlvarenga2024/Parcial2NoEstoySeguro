package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import sv.edu.ues.dam135.parcialdam235.MainActivity;
import sv.edu.ues.dam135.parcialdam235.R;

public class CitaFormActivity extends AppCompatActivity {

    private EditText etPaciente, etDoctor, etFecha, etMotivo;
    private Button btnGuardar, btnEliminar;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private String docId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cita_form);

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbarCitaForm);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // INICIALIZANDO FIREBASE
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // UI
        etPaciente = findViewById(R.id.etPaciente);
        etDoctor = findViewById(R.id.etDoctor);
        etFecha = findViewById(R.id.etFecha);
        etMotivo = findViewById(R.id.etMotivo);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);

        // EDITAR O NUEVA CITA
        docId = getIntent().getStringExtra("id");

        if (docId == null) {
            getSupportActionBar().setTitle("Agregar Cita");
            btnEliminar.setEnabled(false);
        } else {
            getSupportActionBar().setTitle("Editar Cita");
            // CARGAR DATOS EXISTENTES
            firestore.collection("citas").document(docId).get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            etPaciente.setText(document.getString("paciente"));
                            etDoctor.setText(document.getString("doctor"));
                            etFecha.setText(document.getString("fecha"));
                            etMotivo.setText(document.getString("motivo"));
                        }
                    });
        }

            // GUARDAR CITA
        btnGuardar.setOnClickListener(v -> guardarCita());

        // ELIMINAR CITA
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    // GUARDAR O ACTUALIZAR CITA
    private void guardarCita() {
        String paciente = etPaciente.getText().toString().trim();
        String doctor = etDoctor.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();
        String motivo = etMotivo.getText().toString().trim();

        if (paciente.isEmpty() || doctor.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> cita = new HashMap<>();
        cita.put("paciente", paciente);
        cita.put("doctor", doctor);
        cita.put("fecha", fecha);
        cita.put("motivo", motivo);

        if (docId == null) {
            // NUEVA CITA
            firestore.collection("citas").add(cita)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Cita guardada correctamente", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        finish(); // Vuelve a la lista después de guardar
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            // ACTUALIZAR CITA EXISTENTE
            firestore.collection("citas").document(docId).set(cita)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cita actualizada correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    // LIMPIAR CAMPOS PARA NUEVA CITA
    private void limpiarCampos() {
        etPaciente.setText("");
        etDoctor.setText("");
        etFecha.setText("");
        etMotivo.setText("");
    }

    // CONFIRMACION ANTES DE ELIMAR
    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar cita")
                .setMessage("¿Estás seguro de que deseas eliminar esta cita?")
                .setPositiveButton("Sí", (dialog, which) -> eliminarCita())
                .setNegativeButton("No", null)
                .show();
    }

    // ELIMINANDO DE FIREBASE
    private void eliminarCita() {
        if (docId != null) {
            firestore.collection("citas").document(docId).delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cita eliminada correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    // TOOLBAR
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_home) {

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            return true;

        } else if (id == R.id.action_perfil) {
            FirebaseUser user = auth.getCurrentUser();
            if (user != null) {
                firestore.collection("usuarios").document(user.getUid())
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            String nombre = documentSnapshot.getString("nombre");
                            Intent intent = new Intent(this, PerfilActivity.class);
                            intent.putExtra("nombreUsuario", nombre);
                            startActivity(intent);
                        });
            } else {
                startActivity(new Intent(this, PerfilActivity.class));
            }
            return true;

        } else if (id == R.id.action_mapa) {

            startActivity(new Intent(this, MapaActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
