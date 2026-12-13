package co.edu.biblioteca.usuarios.dto;

import co.edu.biblioteca.usuarios.model.Lector;

public record LectorResponse(Long id, String nombre, String documento, String email, Lector.Tipo tipo) {
    public static LectorResponse de(Lector l) {
        return new LectorResponse(l.getId(), l.getNombre(), l.getDocumento(), l.getEmail(), l.getTipo());
    }
}
