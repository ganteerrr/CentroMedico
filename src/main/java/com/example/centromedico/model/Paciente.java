package com.example.centromedico.model;

import java.util.ArrayList;
import java.util.List;

public class Paciente {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private List<AtencionMedica> atenciones = new ArrayList<>();

    public Paciente(String rut, String nombreCompleto, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
    }

    public Paciente(String rut, String nombreCompleto, String telefono, List<AtencionMedica> atenciones) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        if(atenciones != null){
            this.atenciones = atenciones;
            for (AtencionMedica a : atenciones){
                if(a != null){
                    a.setPaciente(this);
                }
            }
        }
    }

    public void agregarAtencion(AtencionMedica atencion){
        if(atencion != null){
            atenciones.add(atencion);
            atencion.setPaciente(this);
        }
    }



    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public List<AtencionMedica> getAtenciones() {
        return atenciones;
    }

    public void setAtenciones(List<AtencionMedica> atenciones) {
        this.atenciones = atenciones;
    }
}
