package com.mycompany.servicio;

//Sesión administrador y supervisor.
public final class Acceso {

    private Acceso() {
    }
//Variable y ya
    private static Usuario actual;

    //Las vistas la usan para saber quién es el usuario
    public static Usuario actual() {
        return actual;
    }

    static void iniciar(Usuario u) {
        actual = u;
    }

    public static void cerrar() {
        actual = null;
    }
}
