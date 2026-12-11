package encomenda.projeto.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import encomenda.projeto.dto.ProdutoRequest;
import encomenda.projeto.entity.Categoria;
import encomenda.projeto.entity.Produto;
import encomenda.projeto.entity.StatusProduto;
import encomenda.projeto.exception.ConflitoNegocioException;
import encomenda.projeto.repository.ItemEncomendaRepository;
import encomenda.projeto.repository.ProdutoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

  @Mock private ProdutoRepository produtoRepository;

  @Mock private ItemEncomendaRepository itemEncomendaRepository;

  @Mock private CategoriaService categoriaService;

  @InjectMocks private ProdutoService produtoService;

  @Test
  void criaProdutoNaCategoriaInformada() {
    Categoria categoria = new Categoria(1L, "Bebidas");
    when(categoriaService.buscarEntidade(1L)).thenReturn(categoria);
    when(produtoRepository.save(any()))
        .thenReturn(new Produto(2L, "Café", StatusProduto.ATIVO, categoria));

    var resposta = produtoService.criar(new ProdutoRequest("Café", StatusProduto.ATIVO, 1L));

    assertThat(resposta.id()).isEqualTo(2L);
    assertThat(resposta.idCategoria()).isEqualTo(1L);
  }

  @Test
  void atualizaProdutoExistente() {
    Categoria categoria = new Categoria(1L, "Bebidas");
    Produto produto = new Produto(2L, "Café", StatusProduto.ATIVO, categoria);
    when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
    when(categoriaService.buscarEntidade(1L)).thenReturn(categoria);
    when(produtoRepository.save(produto)).thenReturn(produto);

    var resposta =
        produtoService.atualizar(2L, new ProdutoRequest("Café premium", StatusProduto.INATIVO, 1L));

    assertThat(resposta.nome()).isEqualTo("Café premium");
    assertThat(resposta.statusProduto()).isEqualTo(StatusProduto.INATIVO);
  }

  @Test
  void naoRemoveProdutoVinculadoAEncomenda() {
    Produto produto = new Produto(2L, "Café", StatusProduto.ATIVO, new Categoria(1L, "Bebidas"));
    when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
    when(itemEncomendaRepository.existsByProduto_Id(2L)).thenReturn(true);

    assertThatThrownBy(() -> produtoService.remover(2L))
        .isInstanceOf(ConflitoNegocioException.class);
  }

  @Test
  void removeProdutoSemEncomendas() {
    Produto produto = new Produto(2L, "Café", StatusProduto.ATIVO, new Categoria(1L, "Bebidas"));
    when(produtoRepository.findById(2L)).thenReturn(Optional.of(produto));
    when(itemEncomendaRepository.existsByProduto_Id(2L)).thenReturn(false);

    produtoService.remover(2L);

    verify(produtoRepository).delete(produto);
  }
}
