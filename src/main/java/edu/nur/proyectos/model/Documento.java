package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.time.LocalDateTime;

/**
 * Representa un archivo o documento adjunto y versionado perteneciente a una entrega.
 */
public class Documento implements Identificable {

    public static final int VERSION_MINIMA = 1;
    public static final int TAMANO_MINIMO_KB = 1;

    private int id;
    private int idEntrega;
    private String nombreArchivo;
    private String rutaAlmacenamiento;
    private String formato;
    private int version;
    private int tamanoKb;
    private LocalDateTime fechaSubida;

    public Documento(int id, int idEntrega, String nombreArchivo, String rutaAlmacenamiento,
                     String formato, int version, int tamanoKb, LocalDateTime fechaSubida) {
        this.id = validarIdNoNegativo(id);
        this.idEntrega = validarIdEntrega(idEntrega);
        this.nombreArchivo = validarTextoObligatorio(nombreArchivo, "nombre de archivo");
        this.rutaAlmacenamiento = validarTextoObligatorio(rutaAlmacenamiento, "ruta de almacenamiento");
        this.formato = validarTextoObligatorio(formato, "formato");
        this.version = validarVersion(version);
        this.tamanoKb = validarTamanoKb(tamanoKb);
        this.fechaSubida = validarFechaSubida(fechaSubida);
    }

    public Documento(int idEntrega, String nombreArchivo, String rutaAlmacenamiento,
                     String formato, int version, int tamanoKb) {
        this(0, idEntrega, nombreArchivo, rutaAlmacenamiento, formato, version, tamanoKb, LocalDateTime.now());
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id);
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = validarIdEntrega(idEntrega);
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = validarTextoObligatorio(nombreArchivo, "nombre de archivo");
    }

    public String getRutaAlmacenamiento() {
        return rutaAlmacenamiento;
    }

    public void setRutaAlmacenamiento(String rutaAlmacenamiento) {
        this.rutaAlmacenamiento = validarTextoObligatorio(rutaAlmacenamiento, "ruta de almacenamiento");
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = validarTextoObligatorio(formato, "formato");
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = validarVersion(version);
    }

    public int getTamanoKb() {
        return tamanoKb;
    }

    public void setTamanoKb(int tamanoKb) {
        this.tamanoKb = validarTamanoKb(tamanoKb);
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = validarFechaSubida(fechaSubida);
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del documento no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdEntrega(int idEntrega) {
        if (idEntrega <= 0) {
            throw new ReglaNegocioException("El identificador de la entrega asociada debe ser mayor que cero.");
        }
        return idEntrega;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del documento es obligatorio.");
        }
        return valor.trim();
    }

    private static int validarVersion(int version) {
        if (version < VERSION_MINIMA) {
            throw new ReglaNegocioException("La versión del documento debe ser mayor o igual a " + VERSION_MINIMA + ".");
        }
        return version;
    }

    private static int validarTamanoKb(int tamanoKb) {
        if (tamanoKb < TAMANO_MINIMO_KB) {
            throw new ReglaNegocioException("El tamaño del documento en KB debe ser mayor que cero.");
        }
        return tamanoKb;
    }

    private static LocalDateTime validarFechaSubida(LocalDateTime fechaSubida) {
        if (fechaSubida == null) {
            throw new ReglaNegocioException("La fecha de subida del documento es obligatoria.");
        }
        return fechaSubida;
    }
}
