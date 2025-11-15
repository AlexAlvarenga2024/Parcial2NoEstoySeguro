package sv.edu.ues.dam135.parcialdam235.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import sv.edu.ues.dam135.parcialdam235.R;
import sv.edu.ues.dam135.parcialdam235.data.Cita;

public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.CitaViewHolder> {

    private final List<Cita> listaCitas;
    private final OnItemClickListener listener;

    // Listener para clicks en cada item
    public interface OnItemClickListener {
        void onItemClick(Cita cita);
    }

    public CitaAdapter(List<Cita> listaCitas, OnItemClickListener listener) {
        this.listaCitas = listaCitas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CitaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cita, parent, false);
        return new CitaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CitaViewHolder holder, int position) {
        Cita cita = listaCitas.get(position);
        holder.bind(cita, listener);
    }

    @Override
    public int getItemCount() {
        return listaCitas == null ? 0 : listaCitas.size();
    }

    static class CitaViewHolder extends RecyclerView.ViewHolder {
        TextView tvPaciente, tvDoctor, tvFecha, tvMotivo;

        CitaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPaciente = itemView.findViewById(R.id.tvPaciente);
            tvDoctor   = itemView.findViewById(R.id.tvDoctor);
            tvFecha    = itemView.findViewById(R.id.tvFecha);
            tvMotivo   = itemView.findViewById(R.id.tvMotivo);
        }

        void bind(Cita cita, OnItemClickListener listener) {
            tvPaciente.setText("Paciente: " + safe(cita.getPaciente()));
            tvDoctor.setText("Doctor: " + safe(cita.getDoctor()));
            tvFecha.setText("Fecha: " + safe(cita.getFecha()));
            tvMotivo.setText("Motivo: " + safe(cita.getMotivo()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(cita);
            });
        }

        private String safe(String s) { return s == null ? "" : s; }
    }
}
