package encomenda.projeto.service;

import encomenda.projeto.dto.CategoriaRequest;
import encomenda.projeto.dto.CategoriaResponse;
import encomenda.projeto.entity.Categoria;
import encomenda.projeto.exception.ConflitoNegocioException;
import encomenda.projeto.exception.RecursoNaoEncontradoException;
import encomenda.projeto.repository.CategoriaRepository;
import encomenda.projeto.repository.ProdutoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoriaService {

  private final CategoriaRepository categoriaRepository;
  private final ProdutoRepository produtoRepository;

  public CategoriaResponse criar(CategoriaRequest request) {
    if (categoriaRepository.existsByNome(request.nome())) {
      throw new ConflitoNegocioException("Já existe uma categoria com esse nome");
    }
    return toResponse(categoriaRepository.save(new Categoria(null, request.nome())));
  }

  public List<CategoriaResponse> listar() {
    return categoriaRepository.findAll().stream().map(this::toResponse).toList();
  }

  public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
    Categoria categoria = buscarEntidade(id);
    if (categoriaRepository.existsByNomeAndIdNot(request.nome(), id)) {
      throw new ConflitoNegocioException("Já existe uma categoria com esse nome");
    }
    categoria.setNome(request.nome());
    return toResponse(categoriaRepository.save(categoria));
  }

  public void remover(Long id) {
    Categoria categoria = buscarEntidade(id);
    if (produtoRepository.existsByCategoria_Id(id)) {
      throw new ConflitoNegocioException(
          "Não é possível remover uma categoria que possui produtos vinculados");
    }
    categoriaRepository.delete(categoria);
  }

  Categoria buscarEntidade(Long id) {
    return categoriaRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada: " + id));
  }

  private CategoriaResponse toResponse(Categoria categoria) {
    return new CategoriaResponse(categoria.getId(), categoria.getNome());
  }
}
