package mx.edu.uth.gps360;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AcercaDeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_acerca_de);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        String[][] integrantes = {
                {"Diego Lucas Júarez Gamboa", "Inicio y Menú"},
                {"Alexis Ojeda Arellano", "Captura"},
                {"Aylin Itzel Moreno Quiroz", "Lista de trayectos"},
                {"Cedric Gutiérrez Bolaños", "Mapa"},
                {"Dulce Anahi Gutiérrez Pérez", "Bienvenida y Acerca de"}
        };

        LinearLayout contenedor = findViewById(R.id.contenedorIntegrantes);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String[] integrante : integrantes) {
            View tarjeta = inflater.inflate(R.layout.acerca_item_integrante, contenedor, false);
            ((TextView) tarjeta.findViewById(R.id.tvInicialIntegrante)).setText(integrante[0].substring(0, 1));
            ((TextView) tarjeta.findViewById(R.id.tvNombreIntegrante)).setText(integrante[0]);
            ((TextView) tarjeta.findViewById(R.id.tvModuloIntegrante)).setText(integrante[1]);
            contenedor.addView(tarjeta);
        }
    }
}