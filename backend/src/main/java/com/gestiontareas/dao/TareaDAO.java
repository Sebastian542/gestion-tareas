package com.gestiontareas.dao;

import com.gestiontareas.modelo.Tarea;
import com.gestiontareas.util.ConexionBD;
import oracle.jdbc.OracleTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TareaDAO {

    private static final Logger logger = LoggerFactory.getLogger(TareaDAO.class);

    public List<Tarea> obtenerTodas() throws SQLException {
        List<Tarea> tareas = new ArrayList<>();
        Connection conexion = null;
        CallableStatement sentencia = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.obtenerConexion();
            sentencia = conexion.prepareCall("{ ? = call TASK_PKG.GET_ALL_TASKS() }");
            sentencia.registerOutParameter(1, OracleTypes.CURSOR);
            sentencia.execute();
            resultado = (ResultSet) sentencia.getObject(1);

            while (resultado.next()) {
                tareas.add(mapearFila(resultado));
            }
        } finally {
            cerrarRecursos(resultado, sentencia, conexion);
        }
        return tareas;
    }

    public Optional<Tarea> obtenerPorId(Long id) throws SQLException {
        Connection conexion = null;
        CallableStatement sentencia = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.obtenerConexion();
            sentencia = conexion.prepareCall("{ ? = call TASK_PKG.GET_TASK_BY_ID(?) }");
            sentencia.registerOutParameter(1, OracleTypes.CURSOR);
            sentencia.setLong(2, id);
            sentencia.execute();
            resultado = (ResultSet) sentencia.getObject(1);

            if (resultado.next()) {
                return Optional.of(mapearFila(resultado));
            }
        } finally {
            cerrarRecursos(resultado, sentencia, conexion);
        }
        return Optional.empty();
    }

    public Long crear(Tarea tarea) throws SQLException {
        Connection conexion = null;
        CallableStatement sentencia = null;

        try {
            conexion = ConexionBD.obtenerConexion();
            sentencia = conexion.prepareCall("{ call TASK_PKG.CREATE_TASK(?, ?, ?) }");
            sentencia.setString(1, tarea.getTitulo());
            sentencia.setString(2, tarea.getDescripcion());
            sentencia.registerOutParameter(3, Types.NUMERIC);
            sentencia.execute();
            return sentencia.getLong(3);
        } finally {
            cerrarRecursos(null, sentencia, conexion);
        }
    }

    public void actualizar(Tarea tarea) throws SQLException {
        Connection conexion = null;
        CallableStatement sentencia = null;

        try {
            conexion = ConexionBD.obtenerConexion();
            sentencia = conexion.prepareCall("{ call TASK_PKG.UPDATE_TASK(?, ?, ?, ?) }");
            sentencia.setLong(1, tarea.getId());
            sentencia.setString(2, tarea.getTitulo());
            sentencia.setString(3, tarea.getDescripcion());
            sentencia.setInt(4, tarea.isCompletada() ? 1 : 0);
            sentencia.execute();
        } finally {
            cerrarRecursos(null, sentencia, conexion);
        }
    }

    public void eliminar(Long id) throws SQLException {
        Connection conexion = null;
        CallableStatement sentencia = null;

        try {
            conexion = ConexionBD.obtenerConexion();
            sentencia = conexion.prepareCall("{ call TASK_PKG.DELETE_TASK(?) }");
            sentencia.setLong(1, id);
            sentencia.execute();
        } finally {
            cerrarRecursos(null, sentencia, conexion);
        }
    }

    private Tarea mapearFila(ResultSet fila) throws SQLException {
        Tarea tarea = new Tarea();
        tarea.setId(fila.getLong("TASK_ID"));
        tarea.setTitulo(fila.getString("TITLE"));
        tarea.setDescripcion(fila.getString("DESCRIPTION"));
        tarea.setCompletada(fila.getInt("COMPLETED") == 1);

        Timestamp creadaEn = fila.getTimestamp("CREATED_AT");
        if (creadaEn != null) {
            tarea.setCreadaEn(creadaEn.toLocalDateTime());
        }

        Timestamp actualizadaEn = fila.getTimestamp("UPDATED_AT");
        if (actualizadaEn != null) {
            tarea.setActualizadaEn(actualizadaEn.toLocalDateTime());
        }

        return tarea;
    }

    private void cerrarRecursos(ResultSet resultado, Statement sentencia, Connection conexion) {
        if (resultado != null) {
            try { resultado.close(); } catch (SQLException ex) {
                logger.error("Error al cerrar ResultSet", ex);
            }
        }
        if (sentencia != null) {
            try { sentencia.close(); } catch (SQLException ex) {
                logger.error("Error al cerrar Statement", ex);
            }
        }
        ConexionBD.cerrarConexion(conexion);
    }
}
