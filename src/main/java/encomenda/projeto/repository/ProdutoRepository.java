package encomenda.projeto.repository;

import encomenda.projeto.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
  boolean existsByCategoria_Id(Long categoriaId);
}
