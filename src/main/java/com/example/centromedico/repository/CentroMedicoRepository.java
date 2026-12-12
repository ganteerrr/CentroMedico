package com.example.centromedico.repository;

import com.example.centromedico.dao.CentroMedicoDao;
import com.example.centromedico.exception.PersistenciaException;
import com.example.centromedico.exception.ValidacionException;
import com.example.centromedico.model.AtencionMedica;
import com.example.centromedico.model.Paciente;

import java.util.List;

public class CentroMedicoRepository {

    private final CentroMedicoDao dao;

    public CentroMedicoRepository(CentroMedicoDao dao) {
        this.dao = dao;
    }

    public List<AtencionMedica> listarAtenciones() throws PersistenciaException {
        return dao.listarTodas();
    }

    public List<Paciente> listarPacientes() throws PersistenciaException {
        return dao.listarPacientes();
    }

    public boolean existeCodigo(String codigo) throws PersistenciaException {
        for (AtencionMedica atencion : dao.listarTodas()) {
            if (atencion.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    public void registrarAtencion(AtencionMedica atencion) throws PersistenciaException {
        dao.guardar(atencion);
    }

    public void actualizarAtencion(AtencionMedica atencion) throws PersistenciaException {
        dao.actualizar(atencion);
    }

    public void eliminarAtencion(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    public void registrarPaciente(Paciente paciente) throws ValidacionException, PersistenciaException {
        if (dao.buscarPacientePorRut(paciente.getRut()).isPresent()) {
            throw new ValidacionException("Ya existe un paciente con RUT " + paciente.getRut() + ".");
        }
        dao.guardarPaciente(paciente);
    }
}
