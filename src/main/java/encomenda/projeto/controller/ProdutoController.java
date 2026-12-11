package encomenda.projeto.controller;

import encomenda.projeto.dto.ProdutoRequest;
import encomenda.projeto.dto.ProdutoResponse;
import encomenda.projeto.service.ProdutoService;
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
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

  private final ProdutoService produtoService;

  @PostMapping
  @PreAuthorize("hasRole('VENDEDOR')")
  public ProdutoResponse criar(@Valid @RequestBody ProdutoRequest request) {
    return produtoService.criar(request);
  }

  @GetMapping
  public List<ProdutoResponse> listar() {
    return produtoService.listar();
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('VENDEDOR')")
  public ProdutoResponse atualizar(
      @PathVariable Long id, @Valid @RequestBody ProdutoRequest request) {
    return produtoService.atualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('VENDEDOR')")
  public void remover(@PathVariable Long id) {
    produtoService.remover(id);
  }
}
