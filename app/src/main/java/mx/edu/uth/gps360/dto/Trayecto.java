package mx.edu.uth.gps360.dto;

import java.util.Date;

public class Trayecto {

    private int id;
    private String usuario;
    private String nombre;
    private String creado_en;  //CHECAR BASE DE DATOS NOMBRE DE PARAMETRO
    private int puntos;



    public int getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }


    public String getNombre() {
        return nombre;
    }


    public String getCreado_en() {
        return creado_en;
    }

    public int getPuntos() {
        return puntos;
    }

}
