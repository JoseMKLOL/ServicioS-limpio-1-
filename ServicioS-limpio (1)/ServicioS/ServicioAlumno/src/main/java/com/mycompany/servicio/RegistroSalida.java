package com.mycompany.servicio;

public class RegistroSalida {

    private String horaSalida;
    private int minutos;
    private String cierre;

    public String getHoraSalida() {
        return horaSalida;
    }

    public int getMinutos() {
        return minutos;
    }

    public boolean esAutomatico() {
        return "AUTOMATICO".equals(cierre);
    }

    public RegistroSalida(String horaSalida, int minutos, String cierre) {
        this.horaSalida = horaSalida;
        this.minutos = minutos;
        this.cierre = cierre;
    }
}
