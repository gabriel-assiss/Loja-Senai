package encomenda.projeto.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import encomenda.projeto.dto.EncomendaRequest;
import encomenda.projeto.dto.ItemEncomendaRequest;
import encomenda.projeto.entity.Categoria;
import encomenda.projeto.entity.Encomenda;
import encomenda.projeto.entity.Produto;
import encomenda.projeto.entity.Role;
import encomenda.projeto.entity.StatusEncomenda;
import encomenda.projeto.entity.StatusProduto;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.exception.AcessoNegadoException;
import encomenda.projeto.repository.EncomendaRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncomendaServiceTest {

  @Mock private EncomendaRepository encomendaRepository;

  @Mock private ProdutoService produtoService;

  @InjectMocks private EncomendaService encomendaService;

  @Test
  void criaEncomendaAssociadaAoClienteAutenticado() {
    Usuario cliente = usuario(7L, Role.CLIENTE);
    Produto produto = new Produto(1L, "Café", StatusProduto.ATIVO, new Categoria(1L, "Bebidas"));
    when(produtoService.buscarEntidade(1L)).thenReturn(produto);
    when(encomendaRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    var resposta =
        encomendaService.criar(
            new EncomendaRequest("Pedido", List.of(new ItemEncomendaRequest(1L))), cliente);

    assertThat(resposta.statusEncomenda()).isEqualTo(StatusEncomenda.PREPARACAO);
    assertThat(resposta.idCliente()).isEqualTo(7L);
    assertThat(resposta.itensEncomenda()).hasSize(1);
  }

  @Test
  void clienteListaSomenteSuasEncomendas() {
    Usuario cliente = usuario(7L, Role.CLIENTE);
    Encomenda encomenda = encomenda(20L, cliente);
    when(encomendaRepository.findAllByCliente_Id(7L)).thenReturn(List.of(encomenda));

    var resposta = encomendaService.listar(cliente);

    assertThat(resposta).hasSize(1);
    assertThat(resposta.getFirst().idCliente()).isEqualTo(7L);
  }

  @Test
  void clienteNaoConsultaEncomendaDeOutroCliente() {
    Usuario dono = usuario(7L, Role.CLIENTE);
    Usuario solicitante = usuario(8L, Role.CLIENTE);
    when(encomendaRepository.findById(20L)).thenReturn(Optional.of(encomenda(20L, dono)));

    assertThatThrownBy(() -> encomendaService.buscar(20L, solicitante))
        .isInstanceOf(AcessoNegadoException.class);
  }

  @Test
  void vendedorPodeListarEncomendasDeQualquerCliente() {
    Usuario cliente = usuario(7L, Role.CLIENTE);
    Usuario vendedor = usuario(9L, Role.VENDEDOR);
    when(encomendaRepository.findAllByCliente_Id(7L)).thenReturn(List.of(encomenda(20L, cliente)));

    var resposta = encomendaService.listarPorCliente(7L, vendedor);

    assertThat(resposta).hasSize(1);
    assertThat(resposta.getFirst().idCliente()).isEqualTo(7L);
  }

  @Test
  void prontaParaBuscarDefineDataDeEntrega() {
    Usuario cliente = usuario(7L, Role.CLIENTE);
    Encomenda encomenda = encomenda(20L, cliente);
    when(encomendaRepository.findById(20L)).thenReturn(Optional.of(encomenda));
    when(encomendaRepository.save(encomenda)).thenReturn(encomenda);

    var resposta = encomendaService.alterarStatus(20L, StatusEncomenda.PRONTA_PARA_BUSCAR);

    assertThat(resposta.dataEntrega()).isNotNull();
  }

  private Usuario usuario(Long id, Role role) {
    return new Usuario(id, "Usuário", id + "@teste.com", "senha", role);
  }

  private Encomenda encomenda(Long id, Usuario cliente) {
    return new Encomenda(
        id,
        "Pedido",
        StatusEncomenda.PREPARACAO,
        LocalDateTime.now(),
        null,
        cliente,
        new ArrayList<>());
  }
}
