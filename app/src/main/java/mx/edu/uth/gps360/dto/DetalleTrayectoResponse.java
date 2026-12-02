package mx.edu.uth.gps360.dto;

import java.util.List;

public class DetalleTrayectoResponse {

    private boolean encontrado;
    private String mensaje;
    List<Coordenadas> coordenadas;

    public boolean isEncontrado() {
        return encontrado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Coordenadas> getCoordenadas() {
        return coordenadas;
    }
}
