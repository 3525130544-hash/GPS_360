package mx.edu.uth.gps360.dto;

import java.util.Date;

public class Coordenadas {
    private Double latitud;
    private Double longitud;
    private String creado_en; //CHECAR BASE DE DATOS NOMBRE DE PARAMETRO

    public Double getLatitud() {
        return latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public String getCreado_en() {
        return creado_en;
    }
}
