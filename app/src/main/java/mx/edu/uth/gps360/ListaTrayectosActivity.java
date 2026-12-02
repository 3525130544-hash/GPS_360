package mx.edu.uth.gps360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
//import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

import mx.edu.uth.gps360.adapters.TrayectoAdapter;
import mx.edu.uth.gps360.dto.Trayecto;
import mx.edu.uth.gps360.dto.TrayectoResponse;
import mx.edu.uth.gps360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListaTrayectosActivity extends AppCompatActivity {

    private RecyclerView rvTrayectos;
    private ProgressBar progress;
    private TextView tvMensaje;
    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        //agregado
        final View raiz = findViewById(R.id.main);
        final int pIzq = raiz.getPaddingLeft();
        final int pArr = raiz.getPaddingTop();
        final int pDer = raiz.getPaddingRight();
        final int pAbj = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(pIzq + systemBars.left, pArr + systemBars.top,
                    pDer + systemBars.right, pAbj + systemBars.bottom);
            return insets;
        });
        //fin


        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));
        rvTrayectos.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }

        // Ya NO se llama cargarTrayectos() aquí
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se ejecuta cada vez que la Activity vuelve a ser visible
        // (por ejemplo, al regresar del mapa después de eliminar)
        cargarTrayectos();
    }

    private void cargarTrayectos() {
        // Mostrar loading
        progress.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);
        rvTrayectos.setVisibility(View.GONE);

        WebApiAdapter.getApiService()
                .getTrayectos(usuario)
                .enqueue(new Callback<TrayectoResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<TrayectoResponse> call,
                                           @NonNull Response<TrayectoResponse> response) {
                        progress.setVisibility(View.GONE);

                        TrayectoResponse body = response.body();

                        // ---- NUEVO: va aquí, antes del if grande ----
                        if (!response.isSuccessful()) {
                            mostrarMensaje("Error del servidor (código " + response.code() + ")");
                            return;
                        }
                        // ---- fin de lo nuevo ----

                        if (response.isSuccessful()
                                && body != null
                                && body.isEncontrado()
                                && body.getTrayectos() != null
                                && !body.getTrayectos().isEmpty()) {

                            List<Trayecto> lista = body.getTrayectos();
                            rvTrayectos.setVisibility(View.VISIBLE);
                            rvTrayectos.setAdapter(new TrayectoAdapter(lista, trayecto -> {
                                abrirTrayecto(trayecto);
                            }));
                        } else {
                            mostrarMensaje("Aún no tienes trayectos registrados");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TrayectoResponse> call,
                                          @NonNull Throwable t) {
                        progress.setVisibility(View.GONE);
                        String error = t.getMessage() != null ? t.getMessage() : "Error desconocido";
                        mostrarMensaje("Error: " + error);
                        // También en Logcat:
                        t.printStackTrace();
                    }
                });
    }

    private void mostrarMensaje(String texto) {
        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);
        rvTrayectos.setVisibility(View.GONE);
    }

    private void abrirTrayecto(Trayecto trayecto) {
        //Toast.makeText(this,
        //        "Elegiste: " + trayecto.getNombre(),
        //        Toast.LENGTH_SHORT).show();
        // Aquí podrías abrir TrayectoActivity con el detalle:
        Intent i = new Intent(this, MapaTrayectoActivity.class);
        i.putExtra("usuario", trayecto.getUsuario());   // dueño del trayecto
        i.putExtra("trayecto", trayecto.getNombre());
        startActivity(i);
    }
}