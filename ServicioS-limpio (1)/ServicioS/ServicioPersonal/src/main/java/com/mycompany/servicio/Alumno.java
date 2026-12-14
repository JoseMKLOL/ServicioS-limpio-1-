package com.mycompany.servicio;

public class Alumno {

    private String numeroControl;
    private String nombre;
    private String apellidos;
    private int horasRequeridas;
    private boolean activo;

    //metodos set
    public void setHorasRequeridas(int horasRequeridas) {
        this.horasRequeridas = horasRequeridas;
    }

    //metodos get
    public String getNumeroControl() {
        return numeroControl;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public int getHorasRequeridas() {
        return horasRequeridas;
    }

    public boolean isActivo() {
        return activo;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    //contructor override
    public Alumno(String numeroControl, String nombre, String apellidos, int horasRequeridas, boolean activo) {
        this.numeroControl = numeroControl;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.horasRequeridas = horasRequeridas;
        this.activo = activo;
    }
}
