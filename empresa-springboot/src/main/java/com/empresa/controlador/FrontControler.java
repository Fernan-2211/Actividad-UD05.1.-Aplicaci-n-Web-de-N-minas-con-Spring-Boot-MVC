// src/main/java/com/empresa/controlador/FrontControler.java
package com.empresa.controlador;

import com.empresa.command.Command;
import com.empresa.empleado.Empleado;
import com.empresa.facade.EmpresaFacade;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/empleados"})
public class FrontControler extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Map<String, Command> comandos;
    private EmpresaFacade empresaFacade;

    @Override
    public void init() throws ServletException {
        empresaFacade = new EmpresaFacade();
        comandos = new HashMap<>();

        comandos.put("listar", (req, res) -> {
            List<Empleado> lista = empresaFacade.listarEmpleados();
            req.setAttribute("lista", lista);
            req.getRequestDispatcher("/views/listar.jsp").forward(req, res);
        });

        comandos.put("buscarSalario", (req, res) ->
            req.getRequestDispatcher("/views/buscarSalario.jsp").forward(req, res));

        comandos.put("buscarEditar", (req, res) ->
            req.getRequestDispatcher("/views/buscarEditar.jsp").forward(req, res));

        comandos.put("editar", (req, res) -> {
            String dni = req.getParameter("dni");
            if (dni == null || dni.isBlank()) {
                req.setAttribute("error", "DNI no proporcionado.");
                req.getRequestDispatcher("/views/error.jsp").forward(req, res);
                return;
            }
            Empleado emp = empresaFacade.buscarEmpleado(dni);
            req.setAttribute("empleados", emp);
            req.getRequestDispatcher("/views/editar.jsp").forward(req, res);
        });

        comandos.put("editarPost", (req, res) -> {
            String dni = req.getParameter("dni");
            String nombre = req.getParameter("nombre");
            String sexoStr = req.getParameter("sexo");
            String catStr = req.getParameter("categoria");
            String anyosStr = req.getParameter("anyos");

            int categoria = Integer.parseInt(catStr);
            int anyos = Integer.parseInt(anyosStr);
            char sexo = sexoStr.toUpperCase().charAt(0);

            Empleado emp = new Empleado(dni, nombre, sexo, categoria, anyos);
            boolean exito = empresaFacade.editarEmpleado(emp);

            if (exito) {
                req.setAttribute("mensaje", "Empleado editado correctamente");
                req.getRequestDispatcher("/views/exito.jsp").forward(req, res);
            } else {
                req.setAttribute("error", "Error al editar empleado");
                req.getRequestDispatcher("/views/error.jsp").forward(req, res);
            }
        });

        comandos.put("mostrarSalario", (req, res) -> {
            String dni = req.getParameter("dni");
            Empleado emp = empresaFacade.buscarEmpleado(dni);
            if (emp == null) {
                req.setAttribute("error", "Empleado no encontrado");
                req.getRequestDispatcher("/views/error.jsp").forward(req, res);
                return;
            }
            int sueldo = empresaFacade.obtenerSalario(dni);
            req.setAttribute("empleado", emp);
            req.setAttribute("sueldo", sueldo);
            req.getRequestDispatcher("/views/mostrarSalario.jsp").forward(req, res);
        });

        comandos.put("buscarParaEditar", (req, res) -> {
            String criterio = req.getParameter("criterio");
            String valor = req.getParameter("valor");
            List<Empleado> lista = empresaFacade.buscarEmpleados(criterio, valor);
            req.setAttribute("lista", lista);
            req.getRequestDispatcher("/views/listarEditar.jsp").forward(req, res);
        });
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        procesar(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        procesar(req, resp);
    }

    private void procesar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String opcion = req.getParameter("opcion");
        if ("POST".equalsIgnoreCase(req.getMethod()) && "editar".equals(opcion)) {
            opcion = "editarPost";
        }

        Command cmd = comandos.get(opcion);
        if (cmd != null) {
            try {
                cmd.execute(req, resp);
            } catch (Exception e) {
                req.setAttribute("error", "Error: " + e.getMessage());
                req.getRequestDispatcher("/views/error.jsp").forward(req, resp);
            }
        } else {
            req.setAttribute("error", "Opción no válida: " + opcion);
            req.getRequestDispatcher("/views/error.jsp").forward(req, resp);
        }
    }
}