package mx.edu.uth.gps360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuPrincipalActivity extends AppCompatActivity {

    private ListView listaDeTrayecto;
    private String[] elementos;
    private String nombreUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listaDeTrayecto = findViewById(R.id.lista_menu);

        elementos = new String[] {
                getString(R.string.menu_option_capture),
                getString(R.string.menu_option_list),
                "Acerca de"
        };

        final int[] iconos = {
            R.drawable.inicio_ic_capturar,
            R.drawable.inicio_ic_lista,
                R.drawable.acerca_ic_info
        };

        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(this,
            R.layout.item_menu, R.id.tvOpcionMenu, elementos) {

            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View vista = super.getView(position, convertView, parent);

                ImageView icono = vista.findViewById(R.id.ivIconoMenu);

                icono.setImageResource(iconos[Math.min(position, iconos.length - 1)]);

                return vista;
            }
        };

        listaDeTrayecto.setAdapter(adaptador);

        listaDeTrayecto.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int i, long l) {
                Intent ii = null;
               switch (i){
                   case 0:
                       ii = new Intent(getApplicationContext(), TrayectoActivity.class);
                       break;
                   case 1:
                       ii = new Intent(MenuPrincipalActivity.this, ListaTrayectosActivity.class);
                       break;
                   case 2:
                       ii = new Intent(MenuPrincipalActivity.this, AcercaDeActivity.class);
                       break;
               }
                if (ii != null) {
                    ii.putExtra("usuario", nombreUsuario);
                    startActivity(ii);
                }
            }
        });
    }
}
