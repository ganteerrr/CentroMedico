package com.example.centromedico.model;

import java.util.List;

public class ProcedimientoMedico extends AtencionMedica implements Ajustable {

    public static final List<String> TIPOS =
            List.of("Curacion", "Curacion Compleja", "Sutura", "Infiltracion", "Nebulizacion");

    private String tipoProcedimiento;
    private double tarifaBase;
    private double recargoExtra;

    public ProcedimientoMedico(String codigo, int duracionMinutos, String estado, String tipoProcedimiento, double tarifaBase) {
        super(codigo, duracionMinutos, estado);
        this.tipoProcedimiento = tipoProcedimiento;
        this.tarifaBase = tarifaBase;
    }

    public ProcedimientoMedico(String codigo, int duracionMinutos, String tipoProcedimiento, double tarifaBase) {
        this(codigo, duracionMinutos, ESTADO_INICIAL, tipoProcedimiento, tarifaBase);
    }

    @Override
    public void activarRecargo() {
        if ("Sutura".equalsIgnoreCase(tipoProcedimiento) || "Curacion Compleja".equalsIgnoreCase(tipoProcedimiento)) {
            recargoExtra = 8000;
        } else if ("Infiltracion".equalsIgnoreCase(tipoProcedimiento)) {
            recargoExtra = 5000;
        } else {
            recargoExtra = 0;
        }
    }

    @Override
    public double calcularCosto() {
        activarRecargo();
        return tarifaBase + recargoExtra;
    }

    @Override
    public String getTipo() {
        return TIPO_PROCEDIMIENTO;
    }

    @Override
    public double getCostoBase() {
        return tarifaBase;
    }

    public String getTipoProcedimiento() {
        return tipoProcedimiento;
    }

    public void setTipoProcedimiento(String tipoProcedimiento) {
        this.tipoProcedimiento = tipoProcedimiento;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(double tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public double getRecargoExtra() {
        return recargoExtra;
    }
}
