package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import sv.edu.ues.dam135.parcialdam235.MainActivity;
import sv.edu.ues.dam135.parcialdam235.R;
import sv.edu.ues.dam135.parcialdam235.data.UserDatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText etCorreo, etPassword;
    private CheckBox cbRecordar;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    private SharedPreferences prefs;
    private UserDatabaseHelper localDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // INICIANDO LA UI
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        cbRecordar = findViewById(R.id.cbRecordar);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegistro = findViewById(R.id.btnRegistro);

        // FIREBASE Y SQLITE
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        localDb = new UserDatabaseHelper(this);
        prefs = getSharedPreferences("userPrefs", MODE_PRIVATE);


        cargarPreferencias();

        btnLogin.setOnClickListener(v -> intentarLogin());
        btnRegistro.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void intentarLogin() {
        String email = etCorreo.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        // VALIDACIONES NECESARIAS
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Correo electrónico inválido", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pass.length() < 8) {
            Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        // COMPROBAMOS QUE LA CONEXION FUNCIONE
        if (hayConexion()) {
            // INICIANDO SESION EN FIREBASE
            auth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener(result -> {
                        String uid = result.getUser().getUid();

                        // GUARDANDO PREFERENCIAS
                        guardarPreferencias(email, pass, cbRecordar.isChecked());

                        firestore.collection("usuarios").document(uid)
                                .get()
                                .addOnSuccessListener(this::abrirMain)
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Error al obtener datos del usuario", Toast.LENGTH_SHORT).show());
                    })
                    .addOnFailureListener(e -> {
                        String mensaje;
                        String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";

                        if (errorMsg.contains("password is invalid")) {
                            mensaje = "La contraseña ingresada es incorrecta.";
                        } else if (errorMsg.contains("no user record")) {
                            mensaje = "El usuario no existe. Verifica tu correo electrónico.";
                        } else if (errorMsg.contains("badly formatted")) {
                            mensaje = "El formato del correo electrónico no es válido.";
                        } else if (errorMsg.contains("blocked all requests")) {
                            mensaje = "Demasiados intentos fallidos. Intenta más tarde.";
                        } else {
                            mensaje = "Correo o contraseña incorrectos. Intenta de nuevo.";
                        }

                        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                    });

        } else {
            // SIN CONEXION
            if (localDb.validarUsuarioLocal(email, pass)) {
                Toast.makeText(this, "Inicio de sesión sin conexión", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("nombreUsuario", "Usuario local");
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Credenciales incorrectas o no guardadas localmente", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ABRIENDO PANTALLA CON EL USERNAME
    private void abrirMain(DocumentSnapshot doc) {
        String nombre = doc.contains("nombre") ? doc.getString("nombre") : "Usuario";
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("nombreUsuario", nombre);
        startActivity(intent);
        finish();
    }

    // GUARDA OREFERENCIAS
    private void guardarPreferencias(String email, String pass, boolean recordar) {
        SharedPreferences.Editor editor = prefs.edit();
        if (recordar) {
            editor.putString("email", email);
            editor.putString("password", pass);
            editor.putBoolean("recordar", true);
        } else {
            editor.clear();
        }
        editor.apply();
    }

    // CARGANDO DATOS
    private void cargarPreferencias() {
        boolean recordar = prefs.getBoolean("recordar", false);
        if (recordar) {
            etCorreo.setText(prefs.getString("email", ""));
            etPassword.setText(prefs.getString("password", ""));
            cbRecordar.setChecked(true);
        }
    }

    // COMPROBAR LA CONEXION
    private boolean hayConexion() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm != null ? cm.getActiveNetworkInfo() : null;
        return netInfo != null && netInfo.isConnected();
    }
}
