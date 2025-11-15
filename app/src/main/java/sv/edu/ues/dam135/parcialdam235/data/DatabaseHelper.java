package sv.edu.ues.dam135.parcialdam235.data;

import android.util.Log;
import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import sv.edu.ues.dam135.parcialdam235.data.Cita;

public class DatabaseHelper {

    private final FirebaseFirestore db;
    private final CollectionReference citasRef;

    public DatabaseHelper() {
        db = FirebaseFirestore.getInstance();
        citasRef = db.collection("citas"); // Nombre de la colección en Firestore
    }

    public void addCita(Cita cita) {
        Map<String, Object> data = new HashMap<>();
        data.put("paciente", cita.getPaciente());
        data.put("doctor", cita.getDoctor());
        data.put("fecha", cita.getFecha());
        data.put("motivo", cita.getMotivo());

        citasRef.add(data)
                .addOnSuccessListener(documentReference ->
                        Log.d("Firestore", "Cita agregada con ID: " + documentReference.getId()))
                .addOnFailureListener(e ->
                        Log.e("Firestore", "Error al agregar cita", e));
    }


    public void getAllCitas(EventListener<QuerySnapshot> listener) {
        citasRef.addSnapshotListener(listener);
    }


    public void updateCita(String id, Cita cita) {
        Map<String, Object> data = new HashMap<>();
        data.put("paciente", cita.getPaciente());
        data.put("doctor", cita.getDoctor());
        data.put("fecha", cita.getFecha());
        data.put("motivo", cita.getMotivo());

        citasRef.document(id).set(data)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Cita actualizada"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error al actualizar cita", e));
    }


    public void deleteCita(String id) {
        citasRef.document(id).delete()
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Cita eliminada"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error al eliminar cita", e));
    }
}
