package mx.edu.utez.registropersona.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.utez.registropersona.model.Persona;
import mx.edu.utez.registropersona.model.PersonaDao;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "PersonaServlet", value = "/persona")
public class PersonaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String rutaBD = req.getServletContext().getRealPath("/") + "/BD_personas.csv";
        PersonaDao dao = new PersonaDao();

        if ("delete".equals(action)) {
            String matricula = req.getParameter("matricula");
            dao.deletePersona(matricula, rutaBD);
            resp.sendRedirect("persona");
            return;
        }

        List<Persona> personas = dao.readPersonas(rutaBD);
        req.getSession().setAttribute("personas", personas);
        resp.sendRedirect("index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String rutaBD = req.getServletContext().getRealPath("/") + "/BD_personas.csv";
        PersonaDao dao = new PersonaDao();

        String nombre = req.getParameter("nombre");
        String apellidos = req.getParameter("apellidos");
        String matricula = req.getParameter("matricula");
        String foto = req.getParameter("foto");
        int edad = Integer.parseInt(req.getParameter("edad"));
        String esMayorDeEdad = edad >= 18 ? "si" : "no";

        Persona p = new Persona();
        p.setNombre(nombre);
        p.setApellidos(apellidos);
        p.setEdad(edad);
        p.setMatricula(matricula);
        p.setFoto(foto);
        p.setEsMayor(esMayorDeEdad);

        if ("update".equals(action)) {
            dao.updatePersona(p, rutaBD);
        } else {
            dao.createPersona(p, rutaBD);
        }

        resp.sendRedirect("persona");
    }
}