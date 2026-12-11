package encomenda.projeto.service;

import encomenda.projeto.dto.ProdutoRequest;
import encomenda.projeto.dto.ProdutoResponse;
import encomenda.projeto.entity.Categoria;
import encomenda.projeto.entity.Produto;
import encomenda.projeto.exception.ConflitoNegocioException;
import encomenda.projeto.exception.RecursoNaoEncontradoException;
import encomenda.projeto.repository.ItemEncomendaRepository;
import encomenda.projeto.repository.ProdutoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProdutoService {

  private final ProdutoRepository produtoRepository;
  private final ItemEncomendaRepository itemEncomendaRepository;
  private final CategoriaService categoriaService;

  public ProdutoResponse criar(ProdutoRequest request) {
    Categoria categoria = categoriaService.buscarEntidade(request.idCategoria());
    Produto produto = new Produto(null, request.nome(), request.statusProduto(), categoria);
    return toResponse(produtoRepository.save(produto));
  }

  public List<ProdutoResponse> listar() {
    return produtoRepository.findAll().stream().map(this::toResponse).toList();
  }

  public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
    Produto produto = buscarEntidade(id);
    Categoria categoria = categoriaService.buscarEntidade(request.idCategoria());
    produto.setNome(request.nome());
    produto.setStatusProduto(request.statusProduto());
    produto.setCategoria(categoria);
    return toResponse(produtoRepository.save(produto));
  }

  public void remover(Long id) {
    Produto produto = buscarEntidade(id);
    if (itemEncomendaRepository.existsByProduto_Id(id)) {
      throw new ConflitoNegocioException(
          "Não é possível remover um produto que já está em encomendas");
    }
    produtoRepository.delete(produto);
  }

  Produto buscarEntidade(Long id) {
    return produtoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));
  }

  private ProdutoResponse toResponse(Produto produto) {
    return new ProdutoResponse(
        produto.getId(),
        produto.getNome(),
        produto.getStatusProduto(),
        produto.getCategoria().getId(),
        produto.getCategoria().getNome());
  }
}
