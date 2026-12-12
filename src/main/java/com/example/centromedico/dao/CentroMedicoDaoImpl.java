package com.example.centromedico.dao;

import com.example.centromedico.config.ConexionMySQL;
import com.example.centromedico.exception.PersistenciaException;
import com.example.centromedico.model.AtencionMedica;
import com.example.centromedico.model.ConsultaMedica;
import com.example.centromedico.model.Paciente;
import com.example.centromedico.model.ProcedimientoMedico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CentroMedicoDaoImpl implements CentroMedicoDao {

    @Override
    public void guardar(AtencionMedica atencion) throws PersistenciaException {
        String sql = """
                INSERT INTO atenciones_medicas (rut_paciente, tipo_atencion, duracion_minutos, estado,
                    costo_base, especialidad, tipo_procedimiento, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        ejecutar(sql, atencion, "guardar la atención");
    }

    @Override
    public void actualizar(AtencionMedica atencion) throws PersistenciaException {
        String sql = """
                UPDATE atenciones_medicas SET rut_paciente = ?, tipo_atencion = ?, duracion_minutos = ?,
                    estado = ?, costo_base = ?, especialidad = ?, tipo_procedimiento = ?
                WHERE codigo = ?
                """;
        ejecutar(sql, atencion, "actualizar la atención");
    }

    private void ejecutar(String sql, AtencionMedica atencion, String accion) throws PersistenciaException {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement(sql);
            asignarDatos(sentencia, atencion);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo " + accion + ": no se encontró el registro.");
            }
        } catch (SQLException e) {
            throw crearError("No se pudo " + accion, e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
    }

    private void asignarDatos(PreparedStatement sentencia, AtencionMedica atencion) throws SQLException {
        sentencia.setString(1, atencion.getPaciente().getRut());
        sentencia.setString(2, atencion.getTipo());
        sentencia.setInt(3, atencion.getDuracionMinutos());
        sentencia.setString(4, atencion.getEstado());
        sentencia.setDouble(5, atencion.getCostoBase());
        sentencia.setNull(6, Types.VARCHAR);
        sentencia.setNull(7, Types.VARCHAR);

        if (atencion instanceof ConsultaMedica consulta) {
            sentencia.setString(6, consulta.getEspecialidad());
        } else if (atencion instanceof ProcedimientoMedico procedimiento) {
            sentencia.setString(7, procedimiento.getTipoProcedimiento());
        }

        sentencia.setString(8, atencion.getCodigo());
    }

    @Override
    public List<AtencionMedica> listarTodas() throws PersistenciaException {
        List<AtencionMedica> lista = new ArrayList<>();
        String sql = """
                SELECT codigo, rut_paciente, tipo_atencion, duracion_minutos, estado,
                    costo_base, especialidad, tipo_procedimiento
                FROM atenciones_medicas
                ORDER BY codigo
                """;

        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery();

            while (resultado.next()) {
                String codigo = resultado.getString("codigo");
                String rut = resultado.getString("rut_paciente");
                int duracion = resultado.getInt("duracion_minutos");
                String estado = resultado.getString("estado");
                double costoBase = resultado.getDouble("costo_base");

                Paciente paciente = buscarPacientePorRut(rut).orElse(new Paciente(rut, null, null));

                AtencionMedica atencion;
                if (AtencionMedica.TIPO_CONSULTA.equals(resultado.getString("tipo_atencion"))) {
                    atencion = new ConsultaMedica(codigo, duracion, estado,
                            resultado.getString("especialidad"), costoBase);
                } else {
                    atencion = new ProcedimientoMedico(codigo, duracion, estado,
                            resultado.getString("tipo_procedimiento"), costoBase);
                }

                paciente.agregarAtencion(atencion);
                lista.add(atencion);
            }
        } catch (SQLException e) {
            throw crearError("No se pudieron leer las atenciones", e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
        return lista;
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement("DELETE FROM atenciones_medicas WHERE codigo = ?");
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar la atención: no se encontró el registro.");
            }
        } catch (SQLException e) {
            throw crearError("No se pudo eliminar la atención", e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
    }

    @Override
    public Optional<Paciente> buscarPacientePorRut(String rut) throws PersistenciaException {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement("SELECT rut, nombre, telefono FROM pacientes WHERE rut = ?");
            sentencia.setString(1, rut);
            ResultSet resultado = sentencia.executeQuery();
            if (resultado.next()) {
                return Optional.of(new Paciente(
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("telefono")));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw crearError("No se pudo buscar el paciente", e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
    }

    @Override
    public List<Paciente> listarPacientes() throws PersistenciaException {
        List<Paciente> lista = new ArrayList<>();
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement("SELECT rut, nombre, telefono FROM pacientes ORDER BY nombre");
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                lista.add(new Paciente(
                        resultado.getString("rut"),
                        resultado.getString("nombre"),
                        resultado.getString("telefono")));
            }
        } catch (SQLException e) {
            throw crearError("No se pudieron leer los pacientes", e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
        return lista;
    }

    @Override
    public void guardarPaciente(Paciente paciente) throws PersistenciaException {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = ConexionMySQL.getConnection();
            sentencia = conexion.prepareStatement("INSERT INTO pacientes (rut, nombre, telefono) VALUES (?, ?, ?)");
            sentencia.setString(1, paciente.getRut());
            sentencia.setString(2, paciente.getNombreCompleto());
            sentencia.setString(3, paciente.getTelefono());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw crearError("No se pudo guardar el paciente", e);
        } finally {
            ConexionMySQL.cerrar(conexion, sentencia);
        }
    }

    private PersistenciaException crearError(String accion, SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            return new PersistenciaException(accion + ": el dato ya existe o está siendo usado por otro registro.", e);
        }
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            return new PersistenciaException(accion + ": no hay conexión con la base de datos. Revisa que MySQL esté encendido.", e);
        }
        return new PersistenciaException(accion + ": " + e.getMessage(), e);
    }
}
