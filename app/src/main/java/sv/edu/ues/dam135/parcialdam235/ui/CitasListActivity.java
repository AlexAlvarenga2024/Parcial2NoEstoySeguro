package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import sv.edu.ues.dam135.parcialdam235.R;
import sv.edu.ues.dam135.parcialdam235.adapter.CitaAdapter;
import sv.edu.ues.dam135.parcialdam235.data.Cita;

public class CitasListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FirebaseFirestore firestore;
    private CitaAdapter adapter;
    private List<Cita> listaCitas;
    private Button btnAddCita;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citas_list);

        // 🟣 Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarCitasList);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Citas");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 📋 Inicializar vistas
        recyclerView = findViewById(R.id.recyclerCitas);
        btnAddCita = findViewById(R.id.btnAddCita);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 🔥 Firebase
        firestore = FirebaseFirestore.getInstance();
        listaCitas = new ArrayList<>();

        // 🔄 Adaptador
        adapter = new CitaAdapter(listaCitas, cita -> abrirFormulario(cita.getId()));
        recyclerView.setAdapter(adapter);

        // Cargar citas desde Firestore
        cargarCitas();

        // ➕ Agregar nueva cita
        btnAddCita.setOnClickListener(v -> {
            Intent intent = new Intent(this, CitaFormActivity.class);
            startActivity(intent);
        });
    }

    // 🔁 Cargar citas en tiempo real
    private void cargarCitas() {
        firestore.collection("citas").addSnapshotListener((snapshots, e) -> {
            if (e != null) {
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            listaCitas.clear();
            if (snapshots != null) {
                for (DocumentSnapshot doc : snapshots.getDocuments()) {
                    Cita cita = new Cita();
                    cita.setId(doc.getId());
                    cita.setPaciente(doc.getString("paciente"));
                    cita.setDoctor(doc.getString("doctor"));
                    cita.setFecha(doc.getString("fecha"));
                    cita.setMotivo(doc.getString("motivo"));
                    listaCitas.add(cita);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    // 📝 Abrir formulario de edición
    private void abrirFormulario(String docId) {
        Intent intent = new Intent(this, CitaFormActivity.class);
        intent.putExtra("id", docId);
        startActivity(intent);
    }

    // 🔽 Menú de tres puntos (Perfil y Ubicación)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // 🎯 Acción del menú
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_perfil) {
            startActivity(new Intent(this, PerfilActivity.class));
            return true;
        } else if (id == R.id.action_mapa) {
            startActivity(new Intent(this, MapaActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
