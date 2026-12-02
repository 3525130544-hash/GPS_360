package mx.edu.uth.gps360.ws;

import mx.edu.uth.gps360.dto.CoordenadaResponse;
import mx.edu.uth.gps360.dto.DetalleTrayectoResponse;
import mx.edu.uth.gps360.dto.EliminarResponse;
import mx.edu.uth.gps360.dto.TrayectoResponse;
import mx.edu.uth.gps360.dto.Usuario;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WebApiService {

    @GET("login.php")
        //QUE METODO UTILIZA PARA CONSUMIR EL WEB SERVICE
        //INDICAR EL NOMBRE DEL WS
    Call<Usuario> validaAcceso(   //LA CLASE RESPONSE DONDE SE ALMACENA LA INFDOR, DONDE VA A COMPLETAR LOS DATOS
            @Query("user") String username,    //PATAMETROS QUE RECIBE EL WEB SERVICE
            @Query("pass") String password
    );

    @GET("guardar_coordenada.php")
    Call<CoordenadaResponse> guardarCoordenada(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto,
            @Query("latitud") double latitud,
            @Query("longitud") double longitud
    );

    @GET("listar_trayectos.php")
    Call<TrayectoResponse> getTrayectos(
            @Query("usuario") String usuario
    );

    @GET("obtener_coordenadas.php")
    Call<DetalleTrayectoResponse> getCoordenadas(
            @Query("usuario") String usuario,
            @Query("trayecto") String trayecto
    );

    //definir un  nuevo metodo que consuma el nuevo webservice listar_trayectos y obtener_coordenadas
    @GET("eliminar_trayecto.php")
    Call<EliminarResponse> eliminarTrayecto(
            @Query("user") String user,
            @Query("trayecto") String trayecto
    );
}

