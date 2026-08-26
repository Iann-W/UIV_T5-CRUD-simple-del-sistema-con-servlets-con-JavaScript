package mx.edu.utez.registropersona.model;

import mx.edu.utez.registropersona.utils.LectorCSV;
import mx.edu.utez.registropersona.utils.RegistroPersona;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class PersonaDao {

    public boolean createPersona(Persona p, String ruta){
        RegistroPersona.escribirNuevaLinea(
                ruta,
                p.getNombre()+","+p.getApellidos()+","+p.getEdad()+","
                        +p.getMatricula()+","+p.getFoto()+","+p.getEsMayor()
        );
        return true;
    }

    public List<Persona> readPersonas(String ruta){
        List<Persona> personas = new ArrayList<>();
        List<String[]> lineas = LectorCSV.leerArchivoCSV(ruta);

        if (lineas == null || lineas.isEmpty()) return personas;

        for (int i = 1; i < lineas.size(); i++) {
            String[] fila = lineas.get(i);
            if (fila == null || fila.length < 6) continue;

            try {
                Persona p = new Persona();
                p.setNombre(fila[0] != null ? fila[0].trim() : "");
                p.setApellidos(fila[1] != null ? fila[1].trim() : "");
                p.setEdad(Integer.parseInt(fila[2].trim()));
                p.setMatricula(fila[3] != null ? fila[3].trim() : "");
                p.setFoto(fila[4] != null ? fila[4].trim() : "");
                p.setEsMayor(fila[5] != null ? fila[5].trim() : "");
                personas.add(p);
            } catch (Exception ignored) {}
        }
        return personas;
    }

    public boolean updatePersona(Persona pActualizada, String ruta) {
        List<Persona> lista = readPersonas(ruta);
        List<String> lineasNuevas = new ArrayList<>();
        lineasNuevas.add("nombre,apellidos,edad,matricula,foto,es_mayor");

        for (Persona p : lista) {
            if (p.getMatricula().equals(pActualizada.getMatricula())) {
                lineasNuevas.add(pActualizada.getNombre() + "," + pActualizada.getApellidos() + "," +
                        pActualizada.getEdad() + "," + pActualizada.getMatricula() + "," +
                        pActualizada.getFoto() + "," + pActualizada.getEsMayor());
            } else {
                lineasNuevas.add(p.getNombre() + "," + p.getApellidos() + "," +
                        p.getEdad() + "," + p.getMatricula() + "," +
                        p.getFoto() + "," + p.getEsMayor());
            }
        }
        guardarEnArchivo(ruta, lineasNuevas);
        return true;
    }

    public boolean deletePersona(String matricula, String ruta) {
        List<Persona> lista = readPersonas(ruta);
        List<String> lineasNuevas = new ArrayList<>();
        lineasNuevas.add("nombre,apellidos,edad,matricula,foto,es_mayor");

        for (Persona p : lista) {
            if (!p.getMatricula().equals(matricula)) {
                lineasNuevas.add(p.getNombre() + "," + p.getApellidos() + "," +
                        p.getEdad() + "," + p.getMatricula() + "," +
                        p.getFoto() + "," + p.getEsMayor());
            }
        }
        guardarEnArchivo(ruta, lineasNuevas);
        return true;
    }

    // Método propio sin depender de RegistroPersona para evitar errores de compilador
    private void guardarEnArchivo(String rutaArchivo, List<String> lineas) {
        Path ruta = Paths.get(rutaArchivo);
        try {
            Files.write(
                    ruta,
                    lineas,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}