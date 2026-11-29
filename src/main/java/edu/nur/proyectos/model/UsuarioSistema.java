package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa un usuario autenticable del sistema con control de rol,
 * documento CI descifrado desde almacenamiento AES y trazabilidad de último acceso.
 */
public final class UsuarioSistema implements Identificable {

    private final int id;
    private final String username;
    private final String nombreCompleto;
    private final String rolSistema;
    private final String ciDescifrado;
    private final boolean activo;
    private final LocalDateTime ultimoAcceso;

    public UsuarioSistema(int id, String username, String nombreCompleto, String rolSistema,
                          String ciDescifrado, boolean activo, LocalDateTime ultimoAcceso) {
        this.id = validarId(id);
        this.username = validarTextoObligatorio(username, "username");
        this.nombreCompleto = validarTextoObligatorio(nombreCompleto, "nombre completo");
        this.rolSistema = validarTextoObligatorio(rolSistema, "rol del sistema");
        this.ciDescifrado = normalizarTextoOpcional(ciDescifrado);
        this.activo = activo;
        this.ultimoAcceso = ultimoAcceso;
    }

    @Override
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRolSistema() {
        return rolSistema;
    }

    public String getCiDescifrado() {
        return ciDescifrado;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    private static int validarId(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del usuario del sistema no puede ser negativo.");
        }
        return id;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del usuario es obligatorio.");
        }
        return valor.trim();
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
        if (!(o instanceof UsuarioSistema otro)) {
            return false;
        }
        return id > 0 && otro.id > 0 ? id == otro.id : Objects.equals(username, otro.username);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(username);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + username + " - " + rolSistema + ")";
    }
}
