package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import sv.edu.ues.dam135.parcialdam235.R;
import sv.edu.ues.dam135.parcialdam235.data.UserDatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNombre, etCorreo, etPassword;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private UserDatabaseHelper localDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 🟣 Inicializar UI
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        Button btnAtras = findViewById(R.id.btnAtras);

        // 🔥 Firebase y base local
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        localDb = new UserDatabaseHelper(this);

        // 🔙 Botón para regresar al login
        btnAtras.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // 📝 Registrar usuario
        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // ✅ Validaciones
        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Correo electrónico inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.length() < 7) {
            Toast.makeText(this, "El nombre debe tener al menos 7 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        // 💡 Contraseña debe ser alfanumérica
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$")) {
            Toast.makeText(this, "La contraseña debe ser alfanumérica (incluir letras y números)", Toast.LENGTH_LONG).show();
            return;
        }

        // ☁️ Intentar registrar en Firebase
        auth.createUserWithEmailAndPassword(correo, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();

                    Map<String, Object> user = new HashMap<>();
                    user.put("nombre", nombre);
                    user.put("correo", correo);

                    firestore.collection("usuarios").document(uid)
                            .set(user)
                            .addOnSuccessListener(aVoid -> {
                                guardarEnSQLite(nombre, correo, password, "sincronizado");

                                Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                                irALogin();
                            })
                            .addOnFailureListener(e -> {
                                guardarEnSQLite(nombre, correo, password, "pendiente");
                                Toast.makeText(this, "Usuario guardado localmente. Conéctate para sincronizar.", Toast.LENGTH_LONG).show();
                                irALogin();
                            });
                })
                .addOnFailureListener(e -> {
                    guardarEnSQLite(nombre, correo, password, "pendiente");
                    Toast.makeText(this, "Usuario guardado localmente. Conéctate para sincronizar.", Toast.LENGTH_LONG).show();
                    irALogin();
                });
    }

    // 💾 Guardar en SQLite
    private void guardarEnSQLite(String nombre, String correo, String password, String estado) {
        try {
            localDb.insertarUsuario(nombre, correo, password, estado);
        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar en SQLite: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // 🔄 Ir al Login después del registro
    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
