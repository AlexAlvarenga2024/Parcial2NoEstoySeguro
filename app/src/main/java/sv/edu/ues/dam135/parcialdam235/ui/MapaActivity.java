package sv.edu.ues.dam135.parcialdam235.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import sv.edu.ues.dam135.parcialdam235.MainActivity;
import sv.edu.ues.dam135.parcialdam235.R;

public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);

        // INICIALIZANDO EN FIREBASE
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbarMapa);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Ubicación");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // INICIALIZANDO EL FRAGMENTO MAPA
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // COORDENADAS
        LatLng ues = new LatLng(13.71622, -89.20323);

        // MARCADOR DE MAPS
        mMap.addMarker(new MarkerOptions()
                .position(ues)
                .title("Universidad de El Salvador - San Salvador"));

        // CENTRAR CAMARA
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ues, 16f));


        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        mMap.getUiSettings().setAllGesturesEnabled(true);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
    }

    //MENU DE TRES PUNTITOS
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    //MENU
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_home) {
            // REDIRECCIONAMIENTO A HOME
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
            }
            return true;

        } else if (id == R.id.action_mapa) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
