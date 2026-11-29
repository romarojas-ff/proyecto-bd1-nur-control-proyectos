package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.util.Objects;

/**
 * Entidad abstracta base para los participantes académicos del sistema.
 */
public abstract class Persona implements Identificable {

    private static final String ARROBA = "@";

    private int id;
    private String ci;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;
    private boolean activo;

    protected Persona(int id, String ci, String nombres, String apellidos,
                      String email, String telefono, boolean activo) {
        this.id = validarId(id);
        this.ci = validarTextoObligatorio(ci, "CI");
        this.nombres = validarTextoObligatorio(nombres, "nombres");
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
        this.email = validarEmail(email);
        this.telefono = normalizarTextoOpcional(telefono);
        this.activo = activo;
    }

    protected Persona(String ci, String nombres, String apellidos, String email, String telefono) {
        this(0, ci, nombres, apellidos, email, telefono, true);
    }

    public abstract String getTipoParticipante();

    public abstract String getResumenPerfil();

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarId(id);
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        this.ci = validarTextoObligatorio(ci, "CI");
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = validarTextoObligatorio(nombres, "nombres");
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = validarTextoObligatorio(apellidos, "apellidos");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = normalizarTextoOpcional(telefono);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    private static int validarId(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador de la persona no puede ser negativo.");
        }
        return id;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio y no puede estar vacío.");
        }
        return valor.trim();
    }

    private static String validarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ReglaNegocioException("El correo electrónico es obligatorio.");
        }
        String limpio = email.trim();
        int posicionArroba = limpio.indexOf(ARROBA);
        if (posicionArroba <= 0 || posicionArroba == limpio.length() - 1) {
            throw new ReglaNegocioException("El correo electrónico debe contener '@' en una posición válida: " + limpio);
        }
        return limpio;
    }

    private static String normalizarTextoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Persona otra = (Persona) o;
        if (id > 0 && otra.id > 0) {
            return id == otra.id;
        }
        return Objects.equals(ci, otra.ci);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(ci);
    }

    @Override
    public String toString() {
        return getTipoParticipante() + "[" + getNombreCompleto() + ", CI=" + ci + "]";
    }
}
