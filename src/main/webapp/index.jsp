<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>CRUD Personas (JSON + JS)</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light p-4">
<div class="container">
    <h2 class="text-center mb-4">Gestión de Personas (AJAX / JSON)</h2>
    <div class="row">

        <!-- Formulario -->
        <div class="col-md-4">
            <div class="card shadow-sm p-3 mb-4">
                <h4 id="formTitle">Registrar Persona</h4>
                <form id="personaForm">
                    <input type="hidden" id="action" value="create">

                    <div class="mb-2">
                        <label>Matrícula</label>
                        <input type="text" id="matricula" class="form-control" required>
                    </div>
                    <div class="mb-2">
                        <label>Nombre</label>
                        <input type="text" id="nombre" class="form-control" required>
                    </div>
                    <div class="mb-2">
                        <label>Apellidos</label>
                        <input type="text" id="apellidos" class="form-control" required>
                    </div>
                    <div class="mb-2">
                        <label>Edad</label>
                        <input type="number" id="edad" class="form-control" required min="1">
                    </div>
                    <div class="mb-2">
                        <label>URL Foto</label>
                        <input type="text" id="foto" class="form-control" placeholder="assets/img/1.png" required>
                    </div>

                    <button type="submit" id="btnSubmit" class="btn btn-primary w-100 mt-2">Guardar</button>
                    <button type="button" id="btnCancelar" class="btn btn-secondary w-100 mt-2 d-none" onclick="cancelarEdicion()">Cancelar</button>
                </form>
            </div>
        </div>

        <!-- Tabla -->
        <div class="col-md-8">
            <div class="card shadow-sm p-3">
                <h4>Lista de Personas</h4>
                <table class="table table-striped align-middle">
                    <thead>
                        <tr>
                            <th>Foto</th>
                            <th>Matrícula</th>
                            <th>Nombre</th>
                            <th>Edad</th>
                            <th>Mayoría</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody id="tablaPersonas">
                        <!-- Se llena dinámicamente con JS -->
                    </tbody>
                </table>
            </div>
        </div>

    </div>
</div>

<script>
    const URL_SERVLET = 'PersonaServlet';

    document.addEventListener('DOMContentLoaded', cargarPersonas);

    function cargarPersonas() {
        // Obligamos al navegador a ignorar la caché para que traiga el JSON nuevo
        fetch(URL_SERVLET, { cache: 'no-store' })
            .then(res => res.json())
            .then(personas => {
                const tbody = document.getElementById('tablaPersonas');
                tbody.innerHTML = '';
                personas.forEach(p => {
                    tbody.innerHTML += `
                        <tr>
                            <td><img src="${p.foto}" width="40" height="40" class="rounded-circle" onerror="this.src='https://via.placeholder.com/40'"></td>
                            <td>${p.matricula}</td>
                            <td>${p.nombre} ${p.apellidos}</td>
                            <td>${p.edad}</td>
                            <td><span class="badge ${p.edad >= 18 ? 'bg-success' : 'bg-danger'}">${p.edad >= 18 ? 'sí' : 'no'}</span></td>
                            <td>
                                <button class="btn btn-sm btn-warning" onclick='prepararEdicion(${JSON.stringify(p)})'>Editar</button>
                                <button class="btn btn-sm btn-danger" onclick="eliminarPersona('${p.matricula}')">Eliminar</button>
                            </td>
                        </tr>
                    `;
                });
            })
            .catch(err => console.error("Error cargando el JSON:", err));
    }

    document.getElementById('personaForm').addEventListener('submit', function(e) {
        e.preventDefault();

        const action = document.getElementById('action').value;
        const edadVal = parseInt(document.getElementById('edad').value);

        const payload = {
            action: action,
            persona: {
                matricula: document.getElementById('matricula').value,
                nombre: document.getElementById('nombre').value,
                apellidos: document.getElementById('apellidos').value,
                edad: edadVal,
                foto: document.getElementById('foto').value,
                esMayor: edadVal >= 18 ? 'si' : 'no'
            }
        };

        fetch(URL_SERVLET, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        })
        .then(res => res.json())
        .then(data => {
            if(data.success) {
                cancelarEdicion();
                cargarPersonas(); // Recarga la tabla sin caché
            }
        });
    });

    function eliminarPersona(matricula) {
        if(!confirm('¿Desea eliminar esta persona?')) return;

        const payload = { action: 'delete', matricula: matricula };

        fetch(URL_SERVLET, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        })
        .then(res => res.json())
        .then(data => {
            if(data.success) cargarPersonas();
        });
    }

    function prepararEdicion(p) {
        document.getElementById('action').value = 'update';
        document.getElementById('formTitle').innerText = 'Editar Persona';
        document.getElementById('matricula').value = p.matricula;
        document.getElementById('matricula').readOnly = true;
        document.getElementById('nombre').value = p.nombre;
        document.getElementById('apellidos').value = p.apellidos;
        document.getElementById('edad').value = p.edad;
        document.getElementById('foto').value = p.foto;

        document.getElementById('btnSubmit').innerText = 'Actualizar';
        document.getElementById('btnSubmit').className = 'btn btn-warning w-100 mt-2';
        document.getElementById('btnCancelar').classList.remove('d-none');
    }

    function cancelarEdicion() {
        document.getElementById('personaForm').reset();
        document.getElementById('action').value = 'create';
        document.getElementById('formTitle').innerText = 'Registrar Persona';
        document.getElementById('matricula').readOnly = false;
        document.getElementById('btnSubmit').innerText = 'Guardar';
        document.getElementById('btnSubmit').className = 'btn btn-primary w-100 mt-2';
        document.getElementById('btnCancelar').classList.add('d-none');
    }
</script>
</body>
</html>