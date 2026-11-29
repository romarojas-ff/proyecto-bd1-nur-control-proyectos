package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

/**
 * Representa a un docente tutor, revisor o miembro del jurado evaluador.
 */
public class Docente extends Persona {

    private static final String TIPO_PARTICIPANTE = "DOCENTE";

    private String gradoAcademico;
    private String especialidadPrincipal;
    private boolean externo;

    public Docente(int id, String ci, String nombres, String apellidos, String email,
                   String telefono, boolean activo, String gradoAcademico,
                   String especialidadPrincipal, boolean externo) {
        super(id, ci, nombres, apellidos, email, telefono, activo);
        this.gradoAcademico = validarTextoObligatorio(gradoAcademico, "grado académico");
        this.especialidadPrincipal = validarTextoObligatorio(especialidadPrincipal, "especialidad principal");
        this.externo = externo;
    }

    public Docente(String ci, String nombres, String apellidos, String email,
                   String telefono, String gradoAcademico, String especialidadPrincipal, boolean externo) {
        super(ci, nombres, apellidos, email, telefono);
        this.gradoAcademico = validarTextoObligatorio(gradoAcademico, "grado académico");
        this.especialidadPrincipal = validarTextoObligatorio(especialidadPrincipal, "especialidad principal");
        this.externo = externo;
    }

    @Override
    public String getTipoParticipante() {
        return TIPO_PARTICIPANTE;
    }

    @Override
    public String getResumenPerfil() {
        String condicion = externo ? "Externo" : "Planta";
        return String.format("%s %s | Especialidad: %s (%s)",
                gradoAcademico, getNombreCompleto(), especialidadPrincipal, condicion);
    }

    public String getGradoAcademico() {
        return gradoAcademico;
    }

    public void setGradoAcademico(String gradoAcademico) {
        this.gradoAcademico = validarTextoObligatorio(gradoAcademico, "grado académico");
    }

    public String getEspecialidadPrincipal() {
        return especialidadPrincipal;
    }

    public void setEspecialidadPrincipal(String especialidadPrincipal) {
        this.especialidadPrincipal = validarTextoObligatorio(especialidadPrincipal, "especialidad principal");
    }

    public boolean isExterno() {
        return externo;
    }

    public void setExterno(boolean externo) {
        this.externo = externo;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del docente es obligatorio.");
        }
        return valor.trim();
    }
}
