package mx.edu.uth.gps360;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Locale;

import mx.edu.uth.gps360.dto.CoordenadaResponse;
import mx.edu.uth.gps360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.res.ColorStateList;

public class TrayectoActivity extends AppCompatActivity {
    private static final long INTERVALO_MS = 10000;
    private EditText etTrayecto;
    private Button btnCaptura;
    private TextView tvEstado;
    private TextView tvUltimaCoordenada;
    private FusedLocationProviderClient clienteUbicacion;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    private boolean capturando = false;
    private int puntosEnviados = 0;
    private String usuario;
    private String trayecto;
    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    resultado -> {
                        Boolean finacces = resultado.get(
                                Manifest.permission.ACCESS_FINE_LOCATION);
                        if (Boolean.TRUE.equals(finacces)){
                            iniciarCaptura();
                        } else {
                            Toast.makeText(this,
                                    "Se necesita el permiso de ubicacion",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
    private void validarYComenzar(){
        trayecto = etTrayecto.getText().toString().trim();
        if(trayecto.isEmpty()) {
            etTrayecto.setError("Escribe el nombre del trayecto");
            return;
        }

        if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarCaptura();
        } else {
            permisosLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")  //El permiso se valido en validar y comenzar()
    private void iniciarCaptura() {
        clienteUbicacion.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        capturando = true;
        puntosEnviados = 0;
        etTrayecto.setEnabled(false);
        btnCaptura.setText("Detener captura");
        btnCaptura.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.captura_detener)));
        tvEstado.setText("Capturando... esperando la primera coordenada");

        //Mantiene la pantalla encendida para que la captura no se interrumpa
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void enviarCoordenada(double latitud, double longitud) {
        tvUltimaCoordenada.setText(String.format(Locale.US, "Ultima: %.7f, %.7f",
                latitud, longitud));

        WebApiAdapter.getApiService()
                .guardarCoordenada(usuario, trayecto, latitud, longitud)
                .enqueue(new Callback<CoordenadaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CoordenadaResponse> call,
                                           @NonNull Response<CoordenadaResponse> response) {
                        CoordenadaResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.isGuardado()) {
                            puntosEnviados++;
                            tvEstado.setText("Capturando... puntos enviados: " + puntosEnviados);
                        } else {
                            tvEstado.setText("El servidor respondio con error (" + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CoordenadaResponse> call, @NonNull Throwable t) {
                        tvEstado.setText("Sin conexion, se reintentara con la siguiente coordenada");
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (capturando) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }
    }


    private void detenerCaptura() {
        clienteUbicacion.removeLocationUpdates(locationCallback);

        capturando = false;
        etTrayecto.setEnabled(true);
        btnCaptura.setText("Iniciar captura");
        btnCaptura.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.captura_iniciar)));
        tvEstado.setText("Captura detenida, Puntos enviados: " + puntosEnviados);

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trayecto);

        etTrayecto = findViewById(R.id.etTrayecto);
        btnCaptura = findViewById(R.id.btnCaptura);
        tvEstado = findViewById(R.id.tvEstado);
        tvUltimaCoordenada = findViewById(R.id.tvUltimaCoordenada);

        //El usuario llega desdde la pantalla de login: intent.putExtra("usuario", user)
        usuario = getIntent().getStringExtra("usuario");
        if (usuario == null){
            usuario = "invitado";
        }

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,
                INTERVALO_MS).setMinUpdateIntervalMillis(INTERVALO_MS / 2).build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();
                if (ubicacion != null) {
                    enviarCoordenada(
                            ubicacion.getLatitude(),
                            ubicacion.getLongitude()
                    );
                }
            }
        };

        btnCaptura.setOnClickListener(v -> {
            if (capturando) {
                detenerCaptura();
            } else {
                validarYComenzar();
            }
        });

        //Evitar salir con el boton atras mientras se esta capturando
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (capturando) {
                    Toast.makeText(TrayectoActivity.this,
                                    "Detén la captura antes de salir", Toast.LENGTH_SHORT).show();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
        /// /////////////////////////////////////////////////////////////////////
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



    }
}