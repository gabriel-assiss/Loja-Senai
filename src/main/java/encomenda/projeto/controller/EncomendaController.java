package encomenda.projeto.controller;

import encomenda.projeto.dto.EncomendaRequest;
import encomenda.projeto.dto.EncomendaResponse;
import encomenda.projeto.entity.StatusEncomenda;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.service.EncomendaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/encomendas")
@RequiredArgsConstructor
public class EncomendaController {

  private final EncomendaService encomendaService;

  @PostMapping
  public EncomendaResponse criar(
      @Valid @RequestBody EncomendaRequest request, @AuthenticationPrincipal Usuario cliente) {
    return encomendaService.criar(request, cliente);
  }

  @GetMapping
  public List<EncomendaResponse> listar(@AuthenticationPrincipal Usuario solicitante) {
    return encomendaService.listar(solicitante);
  }

  @GetMapping("/cliente/{idCliente}")
  public List<EncomendaResponse> listarPorCliente(
      @PathVariable Long idCliente, @AuthenticationPrincipal Usuario solicitante) {
    return encomendaService.listarPorCliente(idCliente, solicitante);
  }

  @GetMapping("/{id}")
  public EncomendaResponse buscar(
      @PathVariable Long id, @AuthenticationPrincipal Usuario solicitante) {
    return encomendaService.buscar(id, solicitante);
  }

  @PatchMapping("/{id}/status")
  @PreAuthorize("hasRole('VENDEDOR')")
  public EncomendaResponse alterarStatus(
      @PathVariable Long id, @RequestParam StatusEncomenda status) {
    return encomendaService.alterarStatus(id, status);
  }

  @DeleteMapping("/{id}")
  public void remover(@PathVariable Long id, @AuthenticationPrincipal Usuario solicitante) {
    encomendaService.remover(id, solicitante);
  }
}
