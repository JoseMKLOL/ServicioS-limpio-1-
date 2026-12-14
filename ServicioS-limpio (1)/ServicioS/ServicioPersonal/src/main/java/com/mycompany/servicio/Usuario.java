package com.mycompany.servicio;

public class Usuario {

    private final int id;
    private final String usuario;
    private final int idRol;
    private final String nombreRol;

    public Usuario(int id, String usuario, int idRol, String nombreRol) {
        this.id = id;
        this.usuario = usuario;
        this.idRol = idRol;
        this.nombreRol = nombreRol;
    }

    public int getId() {
        return id;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public Rol getRol() {
        return Rol.porId(idRol);
    }

    public String getAutor() {
        return nombreRol + " (" + usuario + ")";
    }
}
