package com.example.centromedico.model;

import java.util.List;

public class ConsultaMedica extends AtencionMedica implements Ajustable {

    public static final List<String> ESPECIALIDADES =
            List.of("Medicina General", "Pediatria", "Traumatologia", "Cardiologia", "Dermatologia");

    private String especialidad;
    private double copagoBase;
    private double recargoExtra;

    public ConsultaMedica(String codigo, int duracionMinutos, String estado, String especialidad, double copagoBase) {
        super(codigo, duracionMinutos, estado);
        this.especialidad = especialidad;
        this.copagoBase = copagoBase;
    }

    public ConsultaMedica(String codigo, int duracionMinutos, String especialidad, double copagoBase) {
        this(codigo, duracionMinutos, ESTADO_INICIAL, especialidad, copagoBase);
    }

    @Override
    public void activarRecargo() {
        if ("Traumatologia".equalsIgnoreCase(especialidad)) {
            recargoExtra = 6000;
        } else if ("Pediatria".equalsIgnoreCase(especialidad)) {
            recargoExtra = 3000;
        } else {
            recargoExtra = 0;
        }
    }

    @Override
    public double calcularCosto() {
        activarRecargo();
        return copagoBase + recargoExtra;
    }

    @Override
    public String getTipo() {
        return TIPO_CONSULTA;
    }

    @Override
    public double getCostoBase() {
        return copagoBase;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public double getCopagoBase() {
        return copagoBase;
    }

    public void setCopagoBase(double copagoBase) {
        this.copagoBase = copagoBase;
    }

    public double getRecargoExtra() {
        return recargoExtra;
    }
}
