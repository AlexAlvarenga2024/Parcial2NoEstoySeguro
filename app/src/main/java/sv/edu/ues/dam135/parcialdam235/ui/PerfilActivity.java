package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import sv.edu.ues.dam135.parcialdam235.MainActivity;
import sv.edu.ues.dam135.parcialdam235.R;
import sv.edu.ues.dam135.parcialdam235.data.UserDatabaseHelper;

public class PerfilActivity extends AppCompatActivity {

    private EditText etNombre;
    private Button btnGuardar;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private UserDatabaseHelper localDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        // IMPLEMENTACION DE TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbarPerfil);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mi Perfil");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // FIREBASE Y LOCAL
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        localDb = new UserDatabaseHelper(this);

        // UI
        etNombre = findViewById(R.id.etNombre);
        btnGuardar = findViewById(R.id.btnGuardar);

        cargarNombreActual();

        // GUARDANDO CAMBIOS
        btnGuardar.setOnClickListener(v -> actualizarNombre());

        // INTENTO DE SINCRONIZAR PENDIENTES AL INGRESAR
        sincronizarPendientes();
    }

    // CARGANDO NOMBRE ACTUAL A FIREBASE
    private void cargarNombreActual() {
        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        firestore.collection("usuarios").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        etNombre.setText(documentSnapshot.getString("nombre"));
                    }
                });
    }

    // ACTUALIZAR NOMBRE
    private void actualizarNombre() {
        if (auth.getCurrentUser() == null) return;

        String nuevoNombre = etNombre.getText().toString().trim();
        if (nuevoNombre.isEmpty()) {
            mostrarToast("Por favor ingresa un nombre válido");
            return;
        }
        if (nuevoNombre.length() < 7) {
            mostrarToast("El nombre debe tener al menos 7 caracteres");
            return;
        }

        String correo = auth.getCurrentUser().getEmail();
        String uid = auth.getCurrentUser().getUid();
        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", nuevoNombre);

        if (hayConexion()) {
            // GUARDANDO EN FIRESTORE
            firestore.collection("usuarios").document(uid)
                    .set(datos)
                    .addOnSuccessListener(aVoid -> {
                        localDb.insertarUsuario(nuevoNombre, correo, "", "sincronizado");
                        mostrarToast("Nombre actualizado correctamente");
                    })
                    .addOnFailureListener(e -> {
                        localDb.insertarUsuario(nuevoNombre, correo, "", "pendiente");
                        mostrarToast("Sincronización falló, se guardó localmente");
                    });
        } else {
            // GUARDANDO LOCAL
            localDb.insertarUsuario(nuevoNombre, correo, "", "pendiente");
            mostrarToast("Sin conexión: se guardó localmente");
        }
    }

    // REVISANDO SI HAY CONEXION A INTERNET
    private boolean hayConexion() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    // SINCRONIZANDO USUARIOS PENDIENTES A FIRESTORE
    private void sincronizarPendientes() {
        if (!hayConexion()) return;

        Cursor cursor = localDb.obtenerPendientes();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                String correo = cursor.getString(cursor.getColumnIndexOrThrow("correo"));
                String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
                if (uid == null) continue;

                Map<String, Object> datos = new HashMap<>();
                datos.put("nombre", nombre);

                firestore.collection("usuarios").document(uid)
                        .set(datos)
                        .addOnSuccessListener(aVoid -> {
                            localDb.actualizarEstado(correo, "sincronizado");
                            mostrarToast("Datos sincronizados con la nube");
                        });
            } while (cursor.moveToNext());
            cursor.close();
        }
    }


    private void mostrarToast(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    // MENU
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
            mostrarToast("Ya estás en tu perfil");
            return true;
        } else if (id == R.id.action_mapa) {
            startActivity(new Intent(this, MapaActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sincronizarPendientes();
    }
}
