package mx.edu.utez.registropersona.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class PersonaDao {

    public List<Persona> readPersonas(String ruta) {
        List<Persona> personas = new ArrayList<>();
        try {
            Path path = Paths.get(ruta);
            if (!Files.exists(path)) return personas;

            List<String> lineas = Files.readAllLines(path);
            for (int i = 0; i < lineas.size(); i++) {
                if (i == 0) continue; // Saltar el encabezado del CSV
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) continue;

                String[] datos = linea.split(",");
                if (datos.length >= 6) {
                    Persona p = new Persona();
                    p.setNombre(datos[0].trim());
                    p.setApellidos(datos[1].trim());
                    try {
                        p.setEdad(Integer.parseInt(datos[2].trim()));
                    } catch (NumberFormatException e) {
                        p.setEdad(0);
                    }
                    p.setMatricula(datos[3].trim());
                    p.setFoto(datos[4].trim());
                    p.setEsMayor(datos[5].trim());
                    personas.add(p);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return personas;
    }

    public boolean createPersona(Persona p, String ruta) {
        try {
            String linea = "\n" + p.getNombre() + "," + p.getApellidos() + "," + p.getEdad() + "," +
                    p.getMatricula() + "," + p.getFoto() + "," + p.getEsMayor();
            Files.write(Paths.get(ruta), linea.getBytes(), StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePersona(Persona p, String ruta) {
        List<Persona> lista = readPersonas(ruta);
        boolean encontrado = false;

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getMatricula().equalsIgnoreCase(p.getMatricula())) {
                lista.set(i, p);
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            reescribirCSV(lista, ruta);
        }
        return encontrado;
    }

    public boolean deletePersona(String matricula, String ruta) {
        List<Persona> lista = readPersonas(ruta);
        boolean borrado = lista.removeIf(p -> p.getMatricula().equalsIgnoreCase(matricula));

        if (borrado) {
            reescribirCSV(lista, ruta);
        }
        return borrado;
    }

    private void reescribirCSV(List<Persona> lista, String ruta) {
        try {
            List<String> lineas = new ArrayList<>();
            lineas.add("nombre,apellidos,edad,matricula,foto,es_mayor");
            for (Persona p : lista) {
                lineas.add(p.getNombre() + "," + p.getApellidos() + "," + p.getEdad() + "," +
                        p.getMatricula() + "," + p.getFoto() + "," + p.getEsMayor());
            }
            Files.write(Paths.get(ruta), lineas);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}