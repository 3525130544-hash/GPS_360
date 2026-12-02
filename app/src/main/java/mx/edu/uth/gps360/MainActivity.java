package mx.edu.uth.gps360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import mx.edu.uth.gps360.dto.Usuario;
import mx.edu.uth.gps360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements Callback<Usuario> {

    private EditText campoUsername;
    private EditText campoPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        campoUsername = findViewById(R.id.campoUsername);
        campoPassword = findViewById(R.id.campoPassword);
        btnLogin = findViewById(R.id.btnLogin);
    }

    public void validaAcceso(View v) {
        String username = campoUsername.getText().toString().trim();
        String password = campoPassword.getText().toString().trim();

        // Validación de campos vacíos: no avanza y avisa
        if (username.isEmpty() || password.isEmpty()) {
            if (username.isEmpty()) {
                campoUsername.setError("Ingresa tu username");
            }
            if (password.isEmpty()) {
                campoPassword.setError("Ingresa tu password");
            }
            Toast.makeText(this, "Los campos no pueden estar vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);   // evita pulsaciones repetidas mientras responde el servidor

        Call<Usuario> call = WebApiAdapter.getApiService().validaAcceso(username, password);
        call.enqueue(this);
    }

    @Override
    public void onResponse(Call<Usuario> call, Response<Usuario> response) {
        btnLogin.setEnabled(true);

        if (response.isSuccessful() && response.body() != null) {
            Usuario usuario = response.body();

            if (usuario.isAcceso()) {
                Intent i = new Intent(this, MenuPrincipalActivity.class);
                i.putExtra("param_usuario", usuario);   // se manda el objeto Usuario completo
                startActivity(i);
                finish();   // saca el login de la pila: Atrás en la Actividad 2 cierra la app
            } else {
                Toast.makeText(this, "Username o password incorrectos", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Error del servidor (código " + response.code() + ")", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onFailure(Call<Usuario> call, Throwable t) {
        btnLogin.setEnabled(true);
        Toast.makeText(this, "No se pudo conectar. Revisa tu conexión a Internet", Toast.LENGTH_LONG).show();
    }
}