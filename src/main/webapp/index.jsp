<%@ page import="mx.edu.utez.registropersona.model.Persona" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    if (session.getAttribute("personas") == null) {
        response.sendRedirect("persona");
        return;
    }
%>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Personas</title>
    <link href="assets/css/bootstrap.css" rel="stylesheet">
</head>
<body>
    <main class="container mt-4">
        <h2>CRUD de Personas</h2>
        <div class="row mt-3">
            <div class="col-md-4">
                <form class="card p-3" action="persona" method="post" id="personaForm">
                    <input type="hidden" name="action" id="action" value="create">

                    <label class="form-label" for="matricula">Matrícula:</label>
                    <input class="form-control mb-2" type="text" name="matricula" id="matricula" required>

                    <label class="form-label" for="nombre">Nombre:</label>
                    <input class="form-control mb-2" type="text" name="nombre" id="nombre" required>

                    <label class="form-label" for="apellidos">Apellidos:</label>
                    <input class="form-control mb-2" type="text" name="apellidos" id="apellidos" required>

                    <label class="form-label" for="edad">Edad:</label>
                    <input class="form-control mb-2" type="number" name="edad" id="edad" required>

                    <label class="form-label" for="foto">Foto (URL):</label>
                    <input class="form-control mb-3" type="text" name="foto" id="foto" required>

                    <button class="btn btn-primary" id="btnSubmit" type="submit">Registrar persona</button>
                    <button class="btn btn-secondary mt-2 d-none" id="btnCancelar" type="button" onclick="cancelarEdicion()">Cancelar</button>
                </form>
            </div>

            <div class="col-md-8">
                <%
                    List<Persona> personas = (List<Persona>) session.getAttribute("personas");
                    if (personas == null || personas.isEmpty()) {
                %>
                <h3>No hay personas en la BD</h3>
                <% } else { %>
                <table class="table table-striped border">
                    <thead>
                        <tr>
                            <th>Matrícula</th>
                            <th>Nombre</th>
                            <th>Edad</th>
                            <th>Foto</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Persona p : personas) { %>
                        <tr>
                            <td><%=p.getMatricula()%></td>
                            <td><%=p.getNombre()%> <%=p.getApellidos()%></td>
                            <td><%=p.getEdad()%> (<%=p.getEsMayor()%>)</td>
                            <td><img src="<%=p.getFoto()%>" width="40" alt="Foto"/></td>
                            <td>
                                <button class="btn btn-sm btn-warning"
                                        onclick="editar('<%=p.getMatricula()%>','<%=p.getNombre()%>','<%=p.getApellidos()%>',<%=p.getEdad()%>,'<%=p.getFoto()%>')">
                                    Editar
                                </button>
                                <a href="persona?action=delete&matricula=<%=p.getMatricula()%>"
                                   class="btn btn-sm btn-danger"
                                   onclick="return confirm('¿Seguro de eliminar?')">
                                    Eliminar
                                </a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% } %>
            </div>
        </div>
    </main>

<script>
    function editar(matricula, nombre, apellidos, edad, foto) {
        document.getElementById('action').value = 'update';
        document.getElementById('matricula').value = matricula;
        document.getElementById('matricula').readOnly = true;
        document.getElementById('nombre').value = nombre;
        document.getElementById('apellidos').value = apellidos;
        document.getElementById('edad').value = edad;
        document.getElementById('foto').value = foto;

        document.getElementById('btnSubmit').innerText = 'Actualizar persona';
        document.getElementById('btnSubmit').className = 'btn btn-warning';
        document.getElementById('btnCancelar').classList.remove('d-none');
    }

    function cancelarEdicion() {
        document.getElementById('personaForm').reset();
        document.getElementById('action').value = 'create';
        document.getElementById('matricula').readOnly = false;

        document.getElementById('btnSubmit').innerText = 'Registrar persona';
        document.getElementById('btnSubmit').className = 'btn btn-primary';
        document.getElementById('btnCancelar').classList.add('d-none');
    }
</script>
</body>
</html>