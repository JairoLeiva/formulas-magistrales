// este managed bean reemplaza a PacienteServlet: crud completo de pacientes.
package com.farmacia.bean;

import com.farmacia.dao.IPacienteDAO;
import com.farmacia.dao.PacienteDAOImpl;
import com.farmacia.dto.PacienteDTO;
import com.farmacia.util.Validador;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;

@Named("pacienteBean")
@RequestScoped
public class PacienteBean {

    private final IPacienteDAO dao = new PacienteDAOImpl();

    private List<PacienteDTO> pacientes;
    private List<String> errores = new ArrayList<>();

    private Integer id;
    private String dni;
    private String nombres;
    private String apellidos;
    // la edad se maneja como texto y se valida/parsea a mano en guardar()
    private String edad;
    private String telefono;
    private String tipoPiel = "normal";
    private String alergias;

    public void cargar() {
        pacientes = dao.listar();
        if (id != null) {
            PacienteDTO p = dao.buscarPorId(id);
            if (p != null) {
                dni = p.getDni();
                nombres = p.getNombres();
                apellidos = p.getApellidos();
                edad = String.valueOf(p.getEdad());
                telefono = p.getTelefono();
                tipoPiel = p.getTipoPiel();
                alergias = p.getAlergias();
            }
        }
    }

    public boolean isEditando() {
        return id != null;
    }

    public String guardar() {
        errores = new ArrayList<>();
        Integer edadNum = Validador.parseEnteroSeguro(edad);

        if (!Validador.esDniValido(dni)) {
            errores.add(Validador.msg("val.dni.invalido"));
        } else if (dao.existeDni(dni, id)) {
            errores.add(Validador.msg("val.dni.duplicado"));
        }
        if (!Validador.esTextoValido(nombres, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Nombres", 2));
        }
        if (!Validador.esTextoValido(apellidos, 2)) {
            errores.add(Validador.msg("val.texto.corto", "Apellidos", 2));
        }
        if (!Validador.esEdadValida(edadNum)) {
            errores.add(Validador.msg("val.edad.invalida"));
        }

        if (!errores.isEmpty()) {
            pacientes = dao.listar();
            return null;
        }

        PacienteDTO p = new PacienteDTO();
        p.setDni(dni.trim());
        p.setNombres(nombres.trim());
        p.setApellidos(apellidos.trim());
        p.setEdad(edadNum);
        p.setTelefono(telefono);
        p.setTipoPiel(tipoPiel);
        p.setAlergias(alergias);

        boolean ok;
        if (id != null) {
            p.setId(id);
            ok = dao.actualizar(p);
        } else {
            ok = dao.guardar(p);
        }

        if (!ok) {
            errores.add(Validador.msg(id != null ? "msg.error.actualizar" : "msg.error.guardar"));
            pacientes = dao.listar();
            return null;
        }
        return "pacientes?faces-redirect=true";
    }

    public String eliminar(int idBorrar) {
        dao.eliminar(idBorrar);
        return "pacientes?faces-redirect=true";
    }

    public List<PacienteDTO> getPacientes() { return pacientes; }
    public List<String> getErrores() { return errores; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEdad() { return edad; }
    public void setEdad(String edad) { this.edad = edad; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getTipoPiel() { return tipoPiel; }
    public void setTipoPiel(String tipoPiel) { this.tipoPiel = tipoPiel; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }
}
