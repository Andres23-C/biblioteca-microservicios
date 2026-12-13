package co.edu.biblioteca.usuarios.dto;

import co.edu.biblioteca.usuarios.model.Usuario;

public record UsuarioResponse(Long id, String email, Usuario.Rol rol) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmail(), u.getRol());
    }
}
