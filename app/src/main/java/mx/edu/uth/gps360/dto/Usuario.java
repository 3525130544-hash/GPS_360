package mx.edu.uth.gps360.dto;

import java.io.Serializable;

// Representa exactamente la respuesta JSON de acceso.php
public class Usuario implements Serializable {
    private boolean acceso;
    private String username;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correoElectronico;
    private int idPerfil;

    public boolean isAcceso() { return acceso; }
    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public String getApellidoPaterno() { return apellidoPaterno; }
    public String getApellidoMaterno() { return apellidoMaterno; }
    public String getCorreoElectronico() { return correoElectronico; }
    public int getIdPerfil() { return idPerfil; }
}
