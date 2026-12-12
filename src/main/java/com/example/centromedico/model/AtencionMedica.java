package com.example.centromedico.model;

import java.util.List;

public abstract class AtencionMedica {

    public static final String TIPO_CONSULTA = "CONSULTA";
    public static final String TIPO_PROCEDIMIENTO = "PROCEDIMIENTO";
    public static final List<String> ESTADOS = List.of("PROGRAMADA", "EN_CURSO", "REALIZADA");
    public static final String ESTADO_INICIAL = ESTADOS.get(0);

    private String codigo;
    private int duracionMinutos;
    private String estado;
    private Paciente paciente;

    public AtencionMedica(String codigo, int duracionMinutos, String estado) {
        this.codigo = codigo;
        this.duracionMinutos = duracionMinutos;
        this.estado = estado;
    }

    public boolean avanzarEstado() {
        int posicion = ESTADOS.indexOf(estado);
        if (posicion < 0 || posicion == ESTADOS.size() - 1) {
            return false;
        }
        estado = ESTADOS.get(posicion + 1);
        return true;
    }

    public abstract String getTipo();

    public abstract double getCostoBase();

    public abstract double calcularCosto();

    public String getCodigo() {
        return codigo;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
}
