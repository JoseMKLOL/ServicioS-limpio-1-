package com.mycompany.servicio;

public class ResumenHoras {

    private String numeroControl;
    private String alumno;
    private boolean activo;
    private int horasRequeridas;
    private long minutosAsistencias;
    private long minutosAumentos;
    private long minutosDescuentos;
    private long minutosTotales;
    private long minutosFaltantes;
    private double porcentaje;

    public void setNumeroControl(String numeroControl) {
        this.numeroControl = numeroControl;
    }

    public void setAlumno(String alumno) {
        this.alumno = alumno;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setHorasRequeridas(int horasRequeridas) {
        this.horasRequeridas = horasRequeridas;
    }

    public void setMinutosAsistencias(long minutosAsistencias) {
        this.minutosAsistencias = minutosAsistencias;
    }

    public void setMinutosAumentos(long minutosAumentos) {
        this.minutosAumentos = minutosAumentos;
    }

    public void setMinutosDescuentos(long minutosDescuentos) {
        this.minutosDescuentos = minutosDescuentos;
    }

    public void setMinutosTotales(long minutosTotales) {
        this.minutosTotales = minutosTotales;
    }

    public void setMinutosFaltantes(long minutosFaltantes) {
        this.minutosFaltantes = minutosFaltantes;
    }

    public void setPorcentaje(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    public String getNumeroControl() {
        return numeroControl;
    }

    public String getAlumno() {
        return alumno;
    }

    public boolean isActivo() {
        return activo;
    }

    public long getMinutosAsistencias() {
        return minutosAsistencias;
    }

    public long getMinutosAumentos() {
        return minutosAumentos;
    }

    public long getMinutosDescuentos() {
        return minutosDescuentos;
    }

    public long getMinutosTotales() {
        return minutosTotales;
    }

    public long getMinutosFaltantes() {
        return minutosFaltantes;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public String textoAvance() {
        return Util.hhmm(minutosTotales) + " h de " + horasRequeridas + " h (" + porcentaje + "%)";
    }

    public ResumenHoras() {
    }
}
