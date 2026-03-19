package com.gestiontareas.util;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter("/*")
public class FiltroCors implements Filter {

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {

        HttpServletRequest httpPeticion = (HttpServletRequest) peticion;
        HttpServletResponse httpRespuesta = (HttpServletResponse) respuesta;

        httpRespuesta.setHeader("Access-Control-Allow-Origin", "*");
        httpRespuesta.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpRespuesta.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, Accept");
        httpRespuesta.setHeader("Access-Control-Max-Age", "3600");

        if ("OPTIONS".equalsIgnoreCase(httpPeticion.getMethod())) {
            httpRespuesta.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        cadena.doFilter(peticion, respuesta);
    }
}
