package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.util.Objects;

/**
 * Representa un área o subárea temática jerárquica para clasificar proyectos académicos.
 */
public class AreaTematica implements Identificable {

    public static final int NIVEL_MINIMO = 1;

    private int id;
    private Integer idAreaPadre;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int nivel;

    public AreaTematica(int id, Integer idAreaPadre, String codigo,
                        String nombre, String descripcion, int nivel) {
        this.id = validarId(id);
        this.idAreaPadre = validarIdAreaPadre(idAreaPadre);
        this.codigo = validarTextoObligatorio(codigo, "código");
        this.nombre = validarTextoObligatorio(nombre, "nombre");
        this.descripcion = descripcion != null ? descripcion.trim() : null;
        this.nivel = validarNivel(nivel);
    }

    public AreaTematica(Integer idAreaPadre, String codigo, String nombre, String descripcion, int nivel) {
        this(0, idAreaPadre, codigo, nombre, descripcion, nivel);
    }

    public boolean esAreaRaiz() {
        return idAreaPadre == null;
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarId(id);
    }

    public Integer getIdAreaPadre() {
        return idAreaPadre;
    }

    public void setIdAreaPadre(Integer idAreaPadre) {
        this.idAreaPadre = validarIdAreaPadre(idAreaPadre);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = validarTextoObligatorio(codigo, "código");
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTextoObligatorio(nombre, "nombre");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion.trim() : null;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = validarNivel(nivel);
    }

    private static int validarId(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del área temática no puede ser negativo.");
        }
        return id;
    }

    private static Integer validarIdAreaPadre(Integer idAreaPadre) {
        if (idAreaPadre != null && idAreaPadre <= 0) {
            throw new ReglaNegocioException("El identificador del área padre debe ser mayor que cero.");
        }
        return idAreaPadre;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del área temática es obligatorio.");
        }
        return valor.trim();
    }

    private static int validarNivel(int nivel) {
        if (nivel < NIVEL_MINIMO) {
            throw new ReglaNegocioException("El nivel del área temática debe ser al menos " + NIVEL_MINIMO + ".");
        }
        return nivel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AreaTematica otra)) {
            return false;
        }
        return id > 0 && otra.id > 0 ? id == otra.id : Objects.equals(codigo, otra.codigo);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(codigo);
    }
}
