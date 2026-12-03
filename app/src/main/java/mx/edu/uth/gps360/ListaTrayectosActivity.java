package mx.edu.uth.gps360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTrayectos();
    }

    private void cargarTrayectos() {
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

                        if (!response.isSuccessful()) {
                            mostrarMensaje("Error del servidor (código " + response.code() + ")");
                            return;
                        }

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
        Intent i = new Intent(this, MapaTrayectoActivity.class);
        i.putExtra("usuario", trayecto.getUsuario());
        i.putExtra("trayecto", trayecto.getNombre());
        startActivity(i);
    }
}