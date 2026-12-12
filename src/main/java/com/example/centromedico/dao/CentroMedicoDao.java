package com.example.centromedico.dao;

import com.example.centromedico.exception.PersistenciaException;
import com.example.centromedico.model.AtencionMedica;
import com.example.centromedico.model.Paciente;

import java.util.List;
import java.util.Optional;

public interface CentroMedicoDao {

    void guardar(AtencionMedica atencion) throws PersistenciaException;

    List<AtencionMedica> listarTodas() throws PersistenciaException;

    void actualizar(AtencionMedica atencion) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    Optional<Paciente> buscarPacientePorRut(String rut) throws PersistenciaException;

    List<Paciente> listarPacientes() throws PersistenciaException;

    void guardarPaciente(Paciente paciente) throws PersistenciaException;
}
