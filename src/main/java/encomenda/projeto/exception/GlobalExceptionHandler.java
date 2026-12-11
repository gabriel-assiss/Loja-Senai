package encomenda.projeto.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(RecursoNaoEncontradoException.class)
  ResponseEntity<?> n(RecursoNaoEncontradoException e) {
    return ResponseEntity.status(404).body(new Erro(e.getMessage(), LocalDateTime.now()));
  }

  @ExceptionHandler(AuthenticationException.class)
  ResponseEntity<?> unauthorized(AuthenticationException e) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new Erro("E-mail ou senha inválidos", LocalDateTime.now()));
  }

  @ExceptionHandler(AcessoNegadoException.class)
  ResponseEntity<?> forbidden(AcessoNegadoException e) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(new Erro(e.getMessage(), LocalDateTime.now()));
  }

  @ExceptionHandler(ConflitoNegocioException.class)
  ResponseEntity<?> conflict(ConflitoNegocioException e) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new Erro(e.getMessage(), LocalDateTime.now()));
  }

  @ExceptionHandler({RegraNegocioException.class, MethodArgumentNotValidException.class})
  ResponseEntity<?> b(Exception e) {
    String m =
        e instanceof MethodArgumentNotValidException v
            ? v.getBindingResult().getFieldErrors().stream()
                .map(x -> x.getField() + ": " + x.getDefaultMessage())
                .collect(Collectors.joining(", "))
            : e.getMessage();
    return ResponseEntity.badRequest().body(new Erro(m, LocalDateTime.now()));
  }

  record Erro(String mensagem, LocalDateTime data) {}
}
