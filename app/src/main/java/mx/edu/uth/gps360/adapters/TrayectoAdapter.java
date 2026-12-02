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
        //void OnTrayectoClick(Trayecto trayecto);

        void onTrayectoClick(Trayecto t);
    }
    private final List<Trayecto> trayectos;
    private final OnTrayectoClickListener listener;

    public TrayectoAdapter(List<Trayecto> trayectos,OnTrayectoClickListener listener) {
        this.trayectos = trayectos;
        this.listener = listener;
    }

    static class TrayectoViewHolder extends RecyclerView.ViewHolder{
        TextView tvNombre;
        TextView tvDetalle;

        TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
        }
    }

    //1. Crea un renglon vacio a partir del XML
    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View vista= LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);
        return new TrayectoViewHolder(vista);
    }
    
    //2.Llena el renglon de la posicion indicada
    @Override
    public void onBindViewHolder(@NonNull TrayectoViewHolder holder, int position) {
        Trayecto t = trayectos.get(position);
        holder.tvNombre.setText(t.getNombre());
        holder.tvDetalle.setText(t.getPuntos() + " puntos ·" + t.getCreado_en());
        holder.itemView.setOnClickListener(v -> listener.onTrayectoClick(t));
    }
    
    //3.cuantos renglones hay
    @Override
    public int getItemCount() {
        return trayectos.size();
    }
}

