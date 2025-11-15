package sv.edu.ues.dam135.parcialdam235;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import sv.edu.ues.dam135.parcialdam235.ui.CitaFormActivity;
import sv.edu.ues.dam135.parcialdam235.ui.CitasListActivity;
import sv.edu.ues.dam135.parcialdam235.ui.LoginActivity;
import sv.edu.ues.dam135.parcialdam235.ui.PerfilActivity;
import sv.edu.ues.dam135.parcialdam235.ui.MapaActivity;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private TextView tvBienvenida;
    private Button btnAgregar, btnVer, btnCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // INICIALIZANDO FIREBASE
        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Home");
        }

        //  AJUSTE DE MARGENES PARA BARRAS
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // REFERENCIAS DE UI
        tvBienvenida = findViewById(R.id.tvBienvenida);
        btnAgregar = findViewById(R.id.btnAgregar);
        btnVer = findViewById(R.id.btnVer);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // MOSNTRANDO NOMBRE ACTUAL Y DE USUARIO
        mostrarNombreUsuario();

        // AGREGAR CITA
        btnAgregar.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CitaFormActivity.class)));

        // VER CITAS
        btnVer.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CitasListActivity.class)));

        // CERRAR SESION
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    // MOSTRANDO NOMBRE DE USUARIO DESDE FIREBASE
    private void mostrarNombreUsuario() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            tvBienvenida.setText("Bienvenido a la app de citas");
            return;
        }

        // LEYENDO NOMBRE DESDE FIREBASE
        firestore.collection("usuarios").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        if (nombre != null && !nombre.isEmpty()) {
                            tvBienvenida.setText("Bienvenido, " + nombre + " !");
                        } else {
                            tvBienvenida.setText("Bienvenido, " + user.getEmail() + " !");
                        }
                    } else {
                        tvBienvenida.setText("Bienvenido, " + user.getEmail() + " !");
                    }
                })
                .addOnFailureListener(e -> {
                    tvBienvenida.setText("Bienvenido, " + user.getEmail() + " !");
                });
    }

    // CERRANDO SESION Y VOLVIENDO A LOGIN
    private void cerrarSesion() {
        auth.signOut();
        Toast.makeText(this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    // MENU DE TRES PUNTITOS
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    //MANEJO DE CLICS EN MENU
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_perfil) {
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
            }
            return true;

        } else if (id == R.id.action_mapa) {

            startActivity(new Intent(this, MapaActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // ACTUALIZACION AUTOMATICA DEL NOMBRE
    @Override
    protected void onResume() {
        super.onResume();
        mostrarNombreUsuario();
    }
}
