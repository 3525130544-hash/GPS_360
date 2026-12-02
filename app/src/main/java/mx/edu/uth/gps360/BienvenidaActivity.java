package mx.edu.uth.gps360;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
public class BienvenidaActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable irAlLogin = () -> {
        startActivity(new Intent(BienvenidaActivity.this,
                MainActivity.class));
        finish();
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bienvenida);
        handler.postDelayed(irAlLogin, 2500);   // a los 2.5 segundos abre el login
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(irAlLogin);   // evita abrir el login si elusuario ya salió
    }
}
