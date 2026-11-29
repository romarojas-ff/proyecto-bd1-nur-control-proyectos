package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

/**
 * Representa a un estudiante postulante o participante en un proyecto académico.
 */
public class Estudiante extends Persona {

    public static final int SEMESTRE_MINIMO = 1;
    public static final int SEMESTRE_MAXIMO = 14;
    private static final String TIPO_PARTICIPANTE = "ESTUDIANTE";

    private String codigoRegistro;
    private int idCarrera;
    private int semestreActual;

    public Estudiante(int id, String ci, String nombres, String apellidos, String email,
                      String telefono, boolean activo, String codigoRegistro,
                      int idCarrera, int semestreActual) {
        super(id, ci, nombres, apellidos, email, telefono, activo);
        this.codigoRegistro = validarCodigoRegistro(codigoRegistro);
        this.idCarrera = validarIdCarrera(idCarrera);
        this.semestreActual = validarSemestre(semestreActual);
    }

    public Estudiante(String ci, String nombres, String apellidos, String email,
                      String telefono, String codigoRegistro, int idCarrera, int semestreActual) {
        super(ci, nombres, apellidos, email, telefono);
        this.codigoRegistro = validarCodigoRegistro(codigoRegistro);
        this.idCarrera = validarIdCarrera(idCarrera);
        this.semestreActual = validarSemestre(semestreActual);
    }

    @Override
    public String getTipoParticipante() {
        return TIPO_PARTICIPANTE;
    }

    @Override
    public String getResumenPerfil() {
        return String.format("%s | Reg: %s | Carrera #%d | Semestre %d",
                getNombreCompleto(), codigoRegistro, idCarrera, semestreActual);
    }

    public String getCodigoRegistro() {
        return codigoRegistro;
    }

    public void setCodigoRegistro(String codigoRegistro) {
        this.codigoRegistro = validarCodigoRegistro(codigoRegistro);
    }

    public int getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(int idCarrera) {
        this.idCarrera = validarIdCarrera(idCarrera);
    }

    public int getSemestreActual() {
        return semestreActual;
    }

    public void setSemestreActual(int semestreActual) {
        this.semestreActual = validarSemestre(semestreActual);
    }

    private static String validarCodigoRegistro(String codigoRegistro) {
        if (codigoRegistro == null || codigoRegistro.isBlank()) {
            throw new ReglaNegocioException("El código de registro del estudiante es obligatorio.");
        }
        return codigoRegistro.trim();
    }

    private static int validarIdCarrera(int idCarrera) {
        if (idCarrera <= 0) {
            throw new ReglaNegocioException("El identificador de carrera debe ser mayor que cero.");
        }
        return idCarrera;
    }

    private static int validarSemestre(int semestre) {
        if (semestre < SEMESTRE_MINIMO || semestre > SEMESTRE_MAXIMO) {
            throw new ReglaNegocioException(
                    "El semestre actual debe estar comprendido entre " + SEMESTRE_MINIMO + " y " + SEMESTRE_MAXIMO + ".");
        }
        return semestre;
    }
}
