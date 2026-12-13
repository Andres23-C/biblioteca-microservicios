package co.edu.biblioteca.usuarios.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class Errores {

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail duplicado() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "Ya existe un registro con ese documento o email");
    }
}
