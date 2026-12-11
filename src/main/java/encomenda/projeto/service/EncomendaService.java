package encomenda.projeto.service;

import encomenda.projeto.dto.EncomendaRequest;
import encomenda.projeto.dto.EncomendaResponse;
import encomenda.projeto.dto.ItemEncomendaResponse;
import encomenda.projeto.entity.Encomenda;
import encomenda.projeto.entity.ItemEncomenda;
import encomenda.projeto.entity.Produto;
import encomenda.projeto.entity.Role;
import encomenda.projeto.entity.StatusEncomenda;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.exception.AcessoNegadoException;
import encomenda.projeto.exception.RecursoNaoEncontradoException;
import encomenda.projeto.exception.RegraNegocioException;
import encomenda.projeto.repository.EncomendaRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EncomendaService {

  private final EncomendaRepository encomendaRepository;
  private final ProdutoService produtoService;

  public EncomendaResponse criar(EncomendaRequest request, Usuario cliente) {
    Encomenda encomenda =
        new Encomenda(
            null,
            request.descricao(),
            StatusEncomenda.PREPARACAO,
            LocalDateTime.now(),
            null,
            cliente,
            new ArrayList<>());

    request
        .itensEncomenda()
        .forEach(
            item -> {
              Produto produto = produtoService.buscarEntidade(item.idProduto());
              encomenda
                  .getItensEncomenda()
                  .add(new ItemEncomenda(null, produto.getNome(), produto, encomenda));
            });

    return toResponse(encomendaRepository.save(encomenda));
  }

  public List<EncomendaResponse> listar(Usuario solicitante) {
    List<Encomenda> encomendas =
        solicitante.getRole() == Role.VENDEDOR
            ? encomendaRepository.findAll()
            : encomendaRepository.findAllByCliente_Id(solicitante.getId());
    return encomendas.stream().map(this::toResponse).toList();
  }

  public List<EncomendaResponse> listarPorCliente(Long idCliente, Usuario solicitante) {
    validarAcessoAoCliente(idCliente, solicitante);
    return encomendaRepository.findAllByCliente_Id(idCliente).stream()
        .map(this::toResponse)
        .toList();
  }

  public EncomendaResponse buscar(Long id, Usuario solicitante) {
    Encomenda encomenda = buscarEntidade(id);
    validarAcesso(encomenda, solicitante);
    return toResponse(encomenda);
  }

  public EncomendaResponse alterarStatus(Long id, StatusEncomenda status) {
    Encomenda encomenda = buscarEntidade(id);
    if (status == null) {
      throw new RegraNegocioException("Status é obrigatório");
    }
    encomenda.setStatusEncomenda(status);
    if (status == StatusEncomenda.PRONTA_PARA_BUSCAR) {
      encomenda.setDataEntrega(LocalDateTime.now());
    }
    return toResponse(encomendaRepository.save(encomenda));
  }

  public void remover(Long id, Usuario solicitante) {
    Encomenda encomenda = buscarEntidade(id);
    validarAcesso(encomenda, solicitante);
    encomendaRepository.delete(encomenda);
  }

  private Encomenda buscarEntidade(Long id) {
    return encomendaRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Encomenda não encontrada: " + id));
  }

  private void validarAcesso(Encomenda encomenda, Usuario solicitante) {
    if (solicitante.getRole() != Role.VENDEDOR
        && !Objects.equals(encomenda.getCliente().getId(), solicitante.getId())) {
      throw new AcessoNegadoException("Você não tem permissão para acessar esta encomenda");
    }
  }

  private void validarAcessoAoCliente(Long idCliente, Usuario solicitante) {
    if (solicitante.getRole() != Role.VENDEDOR && !Objects.equals(idCliente, solicitante.getId())) {
      throw new AcessoNegadoException("Você só pode consultar suas próprias encomendas");
    }
  }

  private EncomendaResponse toResponse(Encomenda encomenda) {
    List<ItemEncomendaResponse> itens =
        encomenda.getItensEncomenda().stream()
            .map(
                item ->
                    new ItemEncomendaResponse(
                        item.getId(), item.getNomeProduto(), item.getProduto().getId()))
            .toList();

    return new EncomendaResponse(
        encomenda.getId(),
        encomenda.getCliente().getId(),
        encomenda.getDescricao(),
        encomenda.getStatusEncomenda(),
        encomenda.getDataEncomenda(),
        encomenda.getDataEntrega(),
        itens);
  }
}
