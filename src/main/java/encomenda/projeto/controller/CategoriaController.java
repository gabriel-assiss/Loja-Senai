package encomenda.projeto.controller;

import encomenda.projeto.dto.CategoriaRequest;
import encomenda.projeto.dto.CategoriaResponse;
import encomenda.projeto.service.CategoriaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

  private final CategoriaService categoriaService;

  @PostMapping
  @PreAuthorize("hasRole('VENDEDOR')")
  public CategoriaResponse criar(@Valid @RequestBody CategoriaRequest request) {
    return categoriaService.criar(request);
  }

  @GetMapping
  public List<CategoriaResponse> listar() {
    return categoriaService.listar();
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('VENDEDOR')")
  public CategoriaResponse atualizar(
      @PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
    return categoriaService.atualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('VENDEDOR')")
  public void remover(@PathVariable Long id) {
    categoriaService.remover(id);
  }
}
