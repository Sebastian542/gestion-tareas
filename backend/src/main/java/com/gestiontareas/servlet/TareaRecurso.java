package com.gestiontareas.servlet;

import com.gestiontareas.dao.TareaDAO;
import com.gestiontareas.modelo.Tarea;
import com.gestiontareas.util.RespuestaApi;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Path("/tareas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TareaRecurso {

    private static final Logger logger = LoggerFactory.getLogger(TareaRecurso.class);
    private final TareaDAO tareaDAO = new TareaDAO();

    @GET
    public Response obtenerTodas() {
        try {
            List<Tarea> tareas = tareaDAO.obtenerTodas();
            return Response.ok(RespuestaApi.exitosa("Tareas obtenidas correctamente", tareas)).build();
        } catch (SQLException ex) {
            logger.error("Error al obtener todas las tareas", ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(RespuestaApi.fallida("Error al obtener las tareas: " + ex.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            Optional<Tarea> tarea = tareaDAO.obtenerPorId(id);
            if (tarea.isPresent()) {
                return Response.ok(RespuestaApi.exitosa("Tarea encontrada", tarea.get())).build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(RespuestaApi.fallida("No se encontró la tarea con ID: " + id))
                    .build();
        } catch (SQLException ex) {
            logger.error("Error al obtener la tarea con ID: {}", id, ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(RespuestaApi.fallida("Error al obtener la tarea: " + ex.getMessage()))
                    .build();
        }
    }

    @POST
    public Response crear(Tarea tarea) {
        if (tarea.getTitulo() == null || tarea.getTitulo().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(RespuestaApi.fallida("El título es obligatorio"))
                    .build();
        }
        try {
            Long idGenerado = tareaDAO.crear(tarea);
            Optional<Tarea> tareaCreada = tareaDAO.obtenerPorId(idGenerado);
            return Response.status(Response.Status.CREATED)
                    .entity(RespuestaApi.exitosa("Tarea creada correctamente", tareaCreada.orElse(null)))
                    .build();
        } catch (SQLException ex) {
            logger.error("Error al crear la tarea", ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(RespuestaApi.fallida("Error al crear la tarea: " + ex.getMessage()))
                    .build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, Tarea tarea) {
        if (tarea.getTitulo() == null || tarea.getTitulo().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(RespuestaApi.fallida("El título es obligatorio"))
                    .build();
        }
        try {
            Optional<Tarea> tareaExistente = tareaDAO.obtenerPorId(id);
            if (tareaExistente.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(RespuestaApi.fallida("No se encontró la tarea con ID: " + id))
                        .build();
            }
            tarea.setId(id);
            tareaDAO.actualizar(tarea);
            Optional<Tarea> tareaActualizada = tareaDAO.obtenerPorId(id);
            return Response.ok(RespuestaApi.exitosa("Tarea actualizada correctamente", tareaActualizada.orElse(null))).build();
        } catch (SQLException ex) {
            logger.error("Error al actualizar la tarea con ID: {}", id, ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(RespuestaApi.fallida("Error al actualizar la tarea: " + ex.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        try {
            Optional<Tarea> tareaExistente = tareaDAO.obtenerPorId(id);
            if (tareaExistente.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(RespuestaApi.fallida("No se encontró la tarea con ID: " + id))
                        .build();
            }
            tareaDAO.eliminar(id);
            return Response.ok(RespuestaApi.exitosa("Tarea eliminada correctamente", null)).build();
        } catch (SQLException ex) {
            logger.error("Error al eliminar la tarea con ID: {}", id, ex);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(RespuestaApi.fallida("Error al eliminar la tarea: " + ex.getMessage()))
                    .build();
        }
    }
}
