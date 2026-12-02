package mx.edu.uth.gps360.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mx.edu.uth.gps360.R;
import mx.edu.uth.gps360.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    public interface OnTrayectoClickListener {
        void onTrayectoClick(Trayecto t);
    }
    private final List<Trayecto> trayectos;
    private final OnTrayectoClickListener listener;

    public TrayectoAdapter(List<Trayecto> trayectos, OnTrayectoClickListener listener) {
        this.trayectos = trayectos;
        this.listener = listener;
    }

    static class TrayectoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvDetalle;
        TextView tvPuntos;

        TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
            tvPuntos = itemView.findViewById(R.id.tvPuntos);
        }
    }

    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);
        return new TrayectoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TrayectoViewHolder holder, int position) {
        Trayecto t = trayectos.get(position);
        holder.tvNombre.setText(t.getNombre());
        holder.tvDetalle.setText(t.getCreado_en());
        holder.tvPuntos.setText(t.getPuntos() == 1 ? "1 punto" : t.getPuntos() + " puntos");
        holder.itemView.setOnClickListener(v -> listener.onTrayectoClick(t));
    }

    @Override
    public int getItemCount() {
        return trayectos.size();
    }
}