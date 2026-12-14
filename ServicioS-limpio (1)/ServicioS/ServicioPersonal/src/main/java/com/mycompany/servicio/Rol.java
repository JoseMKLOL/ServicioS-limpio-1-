package com.mycompany.servicio;

public enum Rol {

    ADMIN(1),
    SUPERVISOR(2);

    private final int id;

    private Rol(int id) {
        this.id = id;
    }

    public static Rol porId(int idRol) {
        for (Rol r : values()) {
            if (r.id == idRol) {
                return r;
            }
        }
        return null;
    }
}
