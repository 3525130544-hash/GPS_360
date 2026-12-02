package mx.edu.uth.gps360;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
/// //////////////////////////////////////////////
import androidx.core.content.IntentCompat;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
/// ////////////////////////////////////////////////////
import mx.edu.uth.gps360.dto.Usuario;

public class MenuPrincipalActivity extends AppCompatActivity {

    private ListView listaDeTrayecto;
    private String[] elementos;
/// ///////////////////////////////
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

        // Usuario que llegó del login (MainActivity lo manda con la llave "param_usuario")
        //Usuario u = IntentCompat.getSerializableExtra(getIntent(), "param_usuario", Usuario.class);
        //nombreUsuario = (u != null) ? u.getUsername() : "invitado";



        /*
        elementos = new String[2];
        elementos[0] = "Capturar trayectos";
        elementos[1] = "Lista de trayectos";
        */

        listaDeTrayecto = findViewById(R.id.lista_menu);

        elementos = new String[] {"Capturar trayectos", "Lista de trayectos"};
        ArrayAdapter adaptador = new ArrayAdapter(this, android.R.layout.simple_list_item_1, elementos);
        listaDeTrayecto.setAdapter(adaptador);
        listaDeTrayecto.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int i, long l) {
                Intent ii = null;
                //Toast.makeText(MenuPrincipalActivity.this, "Indice" + i, Toast.LENGTH_SHORT).show(); //CHECAR SI QUITARLO O NO
               switch (i){
                   case 0:
                       Toast.makeText(MenuPrincipalActivity.this,"",Toast.LENGTH_SHORT).show();
                       ii = new Intent(getApplicationContext(), TrayectoActivity.class);
                       break;
                   case 1:
                       ii = new Intent(MenuPrincipalActivity.this, ListaTrayectosActivity.class); //AGREGADO
                       //ii = new Intent(getApplicationContext(), ListaTrayectosActivity.class);----ORIGINAL
                       break;
               }
               //startActivity(ii);
                if (ii != null) {
                    ii.putExtra("usuario", nombreUsuario);   // lo leen TrayectoActivity y ListaTrayectosActivity
                    startActivity(ii);
                }
                /// ///////////////////
            }
        });
    }
}