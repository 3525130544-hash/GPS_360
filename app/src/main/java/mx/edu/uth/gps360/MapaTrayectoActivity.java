package mx.edu.uth.gps360;

import android.graphics.Color;
import android.graphics.drawable.Drawable;//NUEVA
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;//NUEVA

import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.io.File;//NUEVA
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;//NUEVA

import mx.edu.uth.gps360.dto.Coordenadas;
import mx.edu.uth.gps360.dto.DetalleTrayectoResponse;
import mx.edu.uth.gps360.ws.WebApiAdapter;
import mx.edu.uth.gps360.dto.EliminarResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapaTrayectoActivity extends AppCompatActivity {

    private MapView mapa;
    private TextView tvResumen;
    private String usuario;
    private String trayecto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(getCacheDir());

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mapa_trayecto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Datos del trayecto elegido en la lista
        usuario = getIntent().getStringExtra("usuario");
        trayecto = getIntent().getStringExtra("trayecto");

        if (usuario == null || trayecto == null) {
            Toast.makeText(this, "No se indicó qué trayecto mostrar", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        //usuario="invitado";
        //trayecto="Casa-Home";


        Button btnEliminar = findViewById(R.id.btnEliminar);
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());



        TextView tvTitulo = findViewById(R.id.tvTitulo);
        tvTitulo.setText(trayecto);
        tvResumen = findViewById(R.id.tvResumen);

        //GeoPoint lugar = new GeoPoint(19.1645, -98.4765);

        mapa = findViewById(R.id.mapa);
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(15.0);
        mapa.getController().setCenter(new GeoPoint(19.1645, -98.4765));
        //mapa.getController().setCenter(lugar); //---CHECARRRRR

        /*Marker marcador = new Marker(mapa);
        marcador.setPosition(lugar);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setTitle("Algun lugar");
        marcador.setSnippet("En algun lugar de este planeta");
        mapa.getOverlays().add(marcador);
        */
        //mapa.invalidate();   //-----CHECAAAAR
        cargarCoordenadas();

    }

    public void cargarCoordenadas(){
        WebApiAdapter.getApiService().getCoordenadas(usuario, trayecto)
                .enqueue(new Callback<DetalleTrayectoResponse>() {
                    @Override
                    public void onResponse(Call<DetalleTrayectoResponse> call, Response<DetalleTrayectoResponse> response) {
                        DetalleTrayectoResponse body = response.body();
                        if(response.isSuccessful() && body != null && body.isEncontrado()){
                            dibujarTrayecto(body.getCoordenadas());
                        }else {
                            tvResumen.setText("Este trayecto no tiene coordenadas (código " + response.code() + ")");
                        }

                    }

                    @Override
                    public void onFailure(Call<DetalleTrayectoResponse> call, Throwable t) {
                        tvResumen.setText("No se pudo cargar el trayecto: " + t.getMessage());
                    }
                });
    }

    private void dibujarTrayecto(List<Coordenadas> coordenadas) {
        if (coordenadas == null || coordenadas.isEmpty()) {
            tvResumen.setText("No hay coordenadas para este trayecto");
            return;
        }

        List<GeoPoint> puntos = new ArrayList<>();
        for (Coordenadas c : coordenadas) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }

        // 1. Dibujar la línea del trayecto
        Polyline borde = new Polyline(mapa);
        borde.setPoints(puntos);
        borde.getOutlinePaint().setColor(Color.WHITE);
        borde.getOutlinePaint().setStrokeWidth(20f);
        mapa.getOverlays().add(borde);
        
        Polyline caminito = new Polyline(mapa);
        caminito.setPoints(puntos);
        caminito.getOutlinePaint().setColor(Color.parseColor("#273766"));
        caminito.getOutlinePaint().setStrokeWidth(12f);
        mapa.getOverlays().add(caminito);

        for (int i = 1; i < puntos.size() - 1; i++) {
            Marker punto = new Marker(mapa);
            punto.setPosition(puntos.get(i));
            punto.setIcon(ContextCompat.getDrawable(this, R.drawable.mapa_punto));
            punto.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            punto.setTitle("Punto " + (i + 1)); mapa.getOverlays().add(punto);
        }

        // 2. Marcador de INICIO (primer punto)
        GeoPoint inicio = puntos.get(0);
        Marker marcadorInicio = new Marker(mapa);
        marcadorInicio.setPosition(inicio);

        marcadorInicio.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_marcador_inicio));

        marcadorInicio.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorInicio.setTitle("Inicio");
        marcadorInicio.setSnippet("Punto de partida");
        mapa.getOverlays().add(marcadorInicio);

        // 3. Marcador de FIN (último punto)
        GeoPoint fin = puntos.get(puntos.size() - 1);
        Marker marcadorFin = new Marker(mapa);
        marcadorFin.setPosition(fin);

        marcadorFin.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_marcador_fin));

        marcadorFin.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcadorFin.setTitle("Fin");
        marcadorFin.setSnippet("Punto final");
        mapa.getOverlays().add(marcadorFin);

        // 4. Centrar el mapa para ver todo el trayecto
        if (puntos.size() == 1) {
            mapa.getController().setZoom(16.0);
            mapa.getController().setCenter(inicio);
        } else {
            BoundingBox box = BoundingBox.fromGeoPoints(puntos);
            mapa.zoomToBoundingBox(box, true, 80);
        }

        tvResumen.setText("Puntos: " + puntos.size() +
                " | Inicio: " + String.format("%.5f, %.5f", inicio.getLatitude(), inicio.getLongitude()) +
                " | Fin: " + String.format("%.5f, %.5f", fin.getLatitude(), fin.getLongitude()));

        mapa.invalidate();
    }

    private Marker crearMarcador(GeoPoint punto, String titulo, String detalle, int color) {
        Marker m = new Marker(mapa);
        m.setPosition(punto);
        m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        m.setTitle(titulo);
        m.setSnippet(detalle);
        if (m.getIcon() != null) {
            Drawable icono = m.getIcon().mutate();
            icono.setTint(color);      // distinto color para diferenciar inicio y fin
            m.setIcon(icono);
        }
        return m;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapa != null) mapa.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapa != null) mapa.onPause();
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar trayecto")
                .setMessage("¿Estás seguro de que deseas eliminar el trayecto \"" + trayecto + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarTrayecto())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarTrayecto() {
        WebApiAdapter.getApiService()
                .eliminarTrayecto(usuario, trayecto)
                .enqueue(new Callback<EliminarResponse>() {
                    @Override
                    public void onResponse(Call<EliminarResponse> call, Response<EliminarResponse> response) {
                        EliminarResponse body = response.body();

                        if (response.isSuccessful() && body != null && body.isEliminado()) {
                            Toast.makeText(MapaTrayectoActivity.this,
                                    body.getMensaje(), Toast.LENGTH_SHORT).show();
                            // Regresar a la lista (se refrescará al volver)
                            finish();
                        } else {
                            String msg = (body != null) ? body.getMensaje() : "Error al eliminar";
                            Toast.makeText(MapaTrayectoActivity.this, msg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<EliminarResponse> call, Throwable t) {
                        Toast.makeText(MapaTrayectoActivity.this,
                                "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

}
    /*
    private void dibujarTrayecto(List<Coordenadas> coordenadas){
        List<GeoPoint> puntos = new ArrayList<>();
        for (Coordenadas c : coordenadas) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }
        Polyline caminito = new Polyline(mapa);
        caminito.setPoints(puntos);
        caminito.getOutlinePaint().setColor(Color.parseColor("#273766"));
        caminito.getOutlinePaint().setStrokeWidth(10f);
        mapa.getOverlays().add(caminito);
        mapa.invalidate();

    }
    */

