package mx.edu.utez.registropersona.controller;

import com.google.gson.Gson;
import mx.edu.utez.registropersona.model.Persona;
import mx.edu.utez.registropersona.model.PersonaDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "PersonaServlet", value = "/PersonaServlet")
public class PersonaServlet extends HttpServlet {

    private final PersonaDao personaDao = new PersonaDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String rutaBD = req.getServletContext().getRealPath("/") + "/BD_personas.csv";
        List<Persona> lista = personaDao.readPersonas(rutaBD);

        // Retorna la lista en JSON
        resp.getWriter().write(gson.toJson(lista));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String rutaBD = req.getServletContext().getRealPath("/") + "/BD_personas.csv";

        // Leer JSON enviado en el cuerpo de la petición (request body)
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        // Convertir JSON a objeto Java
        PeticionPersona peticion = gson.fromJson(sb.toString(), PeticionPersona.class);
        boolean exito = false;

        if (peticion != null) {
            Persona p = peticion.persona;
            switch (peticion.action) {
                case "create":
                    exito = personaDao.createPersona(p, rutaBD);
                    break;
                case "update":
                    exito = personaDao.updatePersona(p, rutaBD);
                    break;
                case "delete":
                    exito = personaDao.deletePersona(peticion.matricula, rutaBD);
                    break;
            }
        }

        resp.getWriter().write("{\"success\": " + exito + "}");
    }

    // Clase auxiliar para mapear el JSON entrante
    private static class PeticionPersona {
        String action;
        Persona persona;
        String matricula;
    }
}