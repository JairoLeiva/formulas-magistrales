<%-- esta pantalla permite crear una formula seleccionando paciente, insumos y cantidades. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pagina" value="formulas" scope="request"/>
<jsp:include page="header.jsp"/>
<div class="layout">
<jsp:include page="sidebar.jsp"/>

<main class="content">

    <header class="page-header">
        <div>
            <h1 class="page-title">Nueva fórmula magistral</h1>
            <p class="page-subtitle">Arma un preparado combinando insumos del stock</p>
        </div>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas">Cancelar</a>
    </header>

    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/formulas">
        <input type="hidden" name="accion" value="guardar"/>

        <section class="card">
            <h3 class="card-title">Datos generales</h3>

            <div class="form-row">
                <div class="form-group">
                    <label for="codigo">Código</label>
                    <input type="text" id="codigo" name="codigo" required placeholder="FM-005"/>
                </div>
                <div class="form-group">
                    <label for="idPaciente">Paciente</label>
                    <select id="idPaciente" name="idPaciente" required>
                        <option value="">-- Selecciona --</option>
                        <c:forEach var="p" items="${pacientes}">
                            <option value="${p.id}">${p.nombreCompleto} (DNI ${p.dni})</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label for="nombre">Nombre del preparado</label>
                <input type="text" id="nombre" name="nombre" required placeholder="Crema aclarante facial"/>
            </div>

            <div class="form-group">
                <label for="descripcion">Descripción</label>
                <textarea id="descripcion" name="descripcion" rows="2"></textarea>
            </div>

            <div class="form-group">
                <label for="indicaciones">Indicaciones de uso</label>
                <textarea id="indicaciones" name="indicaciones" rows="3"></textarea>
            </div>
        </section>

        <section class="card">
            <div class="card-header-flex">
                <h3 class="card-title">Insumos del preparado</h3>
                <button type="button" class="btn btn-outline btn-sm" onclick="agregarFila()">+ Agregar insumo</button>
            </div>

            <div id="zonaInsumos">
                <div class="detalle-row">
                    <select name="idInsumo" required>
                        <option value="">-- Insumo --</option>
                        <c:forEach var="i" items="${insumos}">
                            <option value="${i.id}">${i.nombre} (${i.unidad})</option>
                        </c:forEach>
                    </select>
                    <input type="number" name="cantidad" step="0.01" min="0.01" placeholder="Cantidad" required/>
                    <button type="button" class="btn btn-danger btn-sm" onclick="quitarFila(this)">×</button>
                </div>
            </div>

            <p class="hint">Mínimo 1 insumo. Las unidades dependen de cada componente.</p>
        </section>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Guardar fórmula</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/formulas">Cancelar</a>
        </div>
    </form>

</main>
</div>

<script>
// guardo la fila modelo y la clono cuando agregan insumos
const filaModelo = `
    <div class="detalle-row">
        <select name="idInsumo" required>
            <option value="">-- Insumo --</option>
            <c:forEach var="i" items="${insumos}">
                <option value="${i.id}">${i.nombre} (${i.unidad})</option>
            </c:forEach>
        </select>
        <input type="number" name="cantidad" step="0.01" min="0.01" placeholder="Cantidad" required/>
        <button type="button" class="btn btn-danger btn-sm" onclick="quitarFila(this)">×</button>
    </div>
`;

function agregarFila() {
    const tmp = document.createElement('div');
    tmp.innerHTML = filaModelo.trim();
    document.getElementById('zonaInsumos').appendChild(tmp.firstChild);
}
function quitarFila(btn) {
    const zona = document.getElementById('zonaInsumos');
    if (zona.querySelectorAll('.detalle-row').length > 1) btn.parentElement.remove();
    else alert('Debe haber al menos un insumo');
}
</script>
</body>
</html>
