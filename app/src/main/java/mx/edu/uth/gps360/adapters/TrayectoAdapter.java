package mx.edu.uth.gps360.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import mx.edu.uth.gps360.R;
import mx.edu.uth.gps360.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    public interface OnTrayectoClickListener {
        //void OnTrayectoClick(Trayecto trayecto);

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

    //1. Crea un renglon vacio a partir del XML
    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);
        return new TrayectoViewHolder(vista);
    }

    //2.Llena el renglon de la posicion indicada
    @Override
    public void onBindViewHolder(@NonNull TrayectoViewHolder holder, int position) {
        Trayecto t = trayectos.get(position);
        holder.tvNombre.setText(t.getNombre());
        holder.tvDetalle.setText(fechaLegible(t.getCreado_en()));
        holder.tvPuntos.setText(t.getPuntos() == 1 ? "1 punto" : t.getPuntos() + " puntos");
        holder.itemView.setOnClickListener(v -> listener.onTrayectoClick(t));
    }

    // Convierte "2026-11-06 16:56:43" en "6 de nov. 2026, 4:56 p.m."
    private String fechaLegible(String creadoEn) {
        try {
            SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            SimpleDateFormat salida = new SimpleDateFormat("d 'de' MMM yyyy, h:mm a", Locale.forLanguageTag("es-MX"));
            Date fecha = entrada.parse(creadoEn);
            return salida.format(fecha);
        } catch (Exception e) {
            return creadoEn;   // si algo falla, se muestra el texto original
        }
    }

    //3.cuantos renglones hay
    @Override
    public int getItemCount() {
        return trayectos.size();
    }
}